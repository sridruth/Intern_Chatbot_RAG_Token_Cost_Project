package com.example.policybot;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

@Component
public class PolicyRetriever {
    private static final int VECTOR_SIZE = 512;
    private static final Pattern WORD = Pattern.compile("[a-z0-9]+");
    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "can", "do", "does", "for", "from",
            "how", "i", "in", "is", "it", "many", "me", "of", "on", "or", "should", "the",
            "this", "to", "what", "when", "where", "who", "with", "you", "your",
            "company", "employee", "employees", "current", "available", "information"
    );
    private final List<Chunk> chunks = new ArrayList<>();

    public PolicyRetriever() throws IOException {
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:knowledge-base/*.txt");
        for (Resource resource : resources) {
            String filename = Objects.requireNonNullElse(resource.getFilename(), "policy.txt");
            if (filename.equalsIgnoreCase("README_KNOWLEDGE_BASE.txt")
                    || filename.equalsIgnoreCase("RAG_Validation_Questions.txt")) continue;
            String text = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            for (String line : text.split("\\R")) {
                String cleaned = line.trim();
                if (cleaned.isEmpty() || cleaned.startsWith("#")
                        || cleaned.startsWith("Purpose:") || cleaned.startsWith("Important:")) continue;
                chunks.add(new Chunk(filename, cleaned, embed(cleaned)));
            }
        }
        if (chunks.isEmpty()) throw new IllegalStateException("No policy documents found on the classpath.");
    }

    public List<Chunk> retrieve(String query, int limit) {
        Set<String> queryTerms = terms(expand(query));
        if (queryTerms.isEmpty()) return List.of();
        Map<Chunk, Double> scores = new HashMap<>();
        for (Chunk chunk : chunks) {
            Set<String> docTerms = terms(chunk.text());
            long overlap = queryTerms.stream().filter(docTerms::contains).count();
            double lexical = overlap / Math.sqrt((double) queryTerms.size() * Math.max(1, docTerms.size()));
            double cosine = cosine(embed(expand(query)), chunk.vector());
            double score = lexical * 0.75 + cosine * 0.25;
            if (overlap > 0 && score >= 0.08) scores.put(chunk, score);
        }
        return scores.entrySet().stream()
                .sorted(Map.Entry.<Chunk, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .distinct()
                .limit(Math.max(0, limit))
                .toList();
    }

    public int size() { return chunks.size(); }

    private static String expand(String text) {
        String normalized = text.toLowerCase(Locale.ROOT);
        if (normalized.contains("wfh") || normalized.contains("remote")) normalized += " work from home";
        if (normalized.contains("holiday") || normalized.contains("vacation")) normalized += " annual leave";
        if (normalized.contains("hotel")) normalized += " domestic hotel reimbursement";
        if (normalized.contains("meal")) normalized += " domestic meal reimbursement";
        if (normalized.contains("phishing")) normalized += " suspected phishing security reporting";
        return normalized;
    }

    private static Set<String> terms(String text) {
        Set<String> result = new HashSet<>();
        var matcher = WORD.matcher(text.toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String term = matcher.group();
            if (!STOP_WORDS.contains(term)) result.add(term);
        }
        return result;
    }

    private static double[] embed(String text) {
        double[] vector = new double[VECTOR_SIZE];
        for (String term : terms(text)) {
            int index = Math.floorMod(term.hashCode(), VECTOR_SIZE);
            vector[index] += 1.0;
        }
        double norm = Math.sqrt(Arrays.stream(vector).map(value -> value * value).sum());
        if (norm > 0) for (int i = 0; i < vector.length; i++) vector[i] /= norm;
        return vector;
    }

    private static double cosine(double[] left, double[] right) {
        double score = 0;
        for (int i = 0; i < left.length; i++) score += left[i] * right[i];
        return score;
    }

    public record Chunk(String source, String text, double[] vector) { }
}
