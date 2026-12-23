package com.example.policybot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PolicyRetrieverTest {
    @Test
    void retrievesTravelPolicyForHotelLimit() throws Exception {
        PolicyRetriever retriever = new PolicyRetriever();

        var results = retriever.retrieve("What is the domestic hotel reimbursement limit?", 5);

        assertFalse(results.isEmpty());
        assertEquals("Travel_Policy.txt", results.get(0).source());
        assertTrue(results.get(0).text().contains("INR 6,000"));
    }
}
