package com.example.policybot;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConversationMemory {
    private final Map<String, List<Message>> conversations = new ConcurrentHashMap<>();

    public List<Message> recent(String id, int maxTokens, int maxMessages) {
        List<Message> messages = conversations.getOrDefault(id, List.of());
        List<Message> selected = new ArrayList<>();
        int used = 0;
        for (int i = messages.size() - 1; i >= 0 && selected.size() < maxMessages; i--) {
            Message message = messages.get(i);
            int count = TokenCounter.count(message.content());
            if (used + count > maxTokens) break;
            selected.add(message);
            used += count;
        }
        Collections.reverse(selected);
        return List.copyOf(selected);
    }

    public List<Message> all(String id) {
        return List.copyOf(conversations.getOrDefault(id, List.of()));
    }

    public void addExchange(String id, String user, String assistant) {
        List<Message> messages = conversations.computeIfAbsent(id, ignored -> new ArrayList<>());
        synchronized (messages) {
            messages.add(new Message("user", user));
            messages.add(new Message("assistant", assistant));
        }
    }

    public void clear(String id) { conversations.remove(id); }

    public record Message(String role, String content) { }
}
