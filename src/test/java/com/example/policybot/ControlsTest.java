package com.example.policybot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ControlsTest {
    @Test
    void rateLimiterAllowsOnlyConfiguredRequestsPerWindow() {
        UserRateLimiter limiter = new UserRateLimiter(2);

        assertTrue(limiter.allow("user-a"));
        assertTrue(limiter.allow("user-a"));
        assertFalse(limiter.allow("user-a"));
        assertTrue(limiter.allow("user-b"));
    }

    @Test
    void memoryReturnsOnlyRecentMessagesWithinTokenBudget() {
        ConversationMemory memory = new ConversationMemory();
        memory.addExchange("c1", "first question", "first answer");
        memory.addExchange("c1", "second question", "second answer");

        var recent = memory.recent("c1", 6, 2);

        assertEquals(2, recent.size());
        assertEquals("second question", recent.get(0).content());
        memory.clear("c1");
        assertTrue(memory.all("c1").isEmpty());
    }
}
