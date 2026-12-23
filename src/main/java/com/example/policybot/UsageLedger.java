package com.example.policybot;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

@Component
public class UsageLedger {
    private final ConcurrentHashMap<Key, DailyUsage> usage = new ConcurrentHashMap<>();

    public boolean canAfford(String user, long projectedTokens, double projectedCost,
                             long maxTokens, double maxCost) {
        DailyUsage current = get(user);
        synchronized (current) {
            return current.totalTokens + projectedTokens <= maxTokens
                    && current.cost + projectedCost <= maxCost;
        }
    }

    public void record(String user, int input, int context, int history, int output, double cost) {
        DailyUsage current = get(user);
        synchronized (current) {
            current.requests.increment();
            current.inputTokens += input;
            current.contextTokens += context;
            current.historyTokens += history;
            current.outputTokens += output;
            current.totalTokens += input + output;
            current.cost += cost;
        }
    }

    public void recordBlocked(String user) {
        get(user).requests.increment();
    }

    public UsageSummary summary(String user) {
        DailyUsage current = get(user);
        synchronized (current) {
            return new UsageSummary(current.requests.sum(), current.inputTokens, current.contextTokens,
                    current.historyTokens, current.outputTokens, current.totalTokens, current.cost);
        }
    }

    private DailyUsage get(String user) {
        return usage.computeIfAbsent(new Key(user, LocalDate.now()), ignored -> new DailyUsage());
    }

    private record Key(String user, LocalDate date) { }
    private static final class DailyUsage {
        private final LongAdder requests = new LongAdder();
        private long inputTokens;
        private long contextTokens;
        private long historyTokens;
        private long outputTokens;
        private long totalTokens;
        private double cost;
    }
    public record UsageSummary(long requests, long inputTokens, long contextTokens, long historyTokens,
                               long outputTokens, long totalTokens, double estimatedCost) { }
}
