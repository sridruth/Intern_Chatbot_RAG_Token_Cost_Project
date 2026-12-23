package com.example.policybot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserRateLimiter {
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final int limit;

    public UserRateLimiter(@Value("${rate-limit.requests-per-minute:10}") int limit) {
        this.limit = limit;
    }

    public boolean allow(String user) {
        long now = System.currentTimeMillis();
        Window window = windows.computeIfAbsent(user, ignored -> new Window(now));
        synchronized (window) {
            if (now - window.startedAt >= 60_000) {
                window.startedAt = now;
                window.requests = 0;
            }
            if (window.requests >= limit) return false;
            window.requests++;
            return true;
        }
    }

    private static final class Window {
        private long startedAt;
        private int requests;
        private Window(long startedAt) { this.startedAt = startedAt; }
    }
}
