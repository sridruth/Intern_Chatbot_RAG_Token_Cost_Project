package com.example.policybot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatServiceTest {
    private PolicyRetriever retriever;
    private ConversationMemory memory;
    private UsageLedger ledger;
    private AiProperties properties;
    private OpenAiChatClient llm;
    private ChatService service;

    @BeforeEach
    void setUp() throws Exception {
        retriever = new PolicyRetriever();
        memory = new ConversationMemory();
        ledger = new UsageLedger();
        properties = new AiProperties();
        llm = mock(OpenAiChatClient.class);
        service = new ChatService(retriever, memory, ledger, properties, llm);
    }

    @Test
    void answersKnownQuestionWithPolicySource() {
        var response = service.chat("alice",
                new ChatService.ChatRequest(null, "How many annual leave days are provided each year?", null));

        assertTrue(response.answer().contains("24 working days"));
        assertTrue(response.sources().contains("Leave_Policy.txt"));
        assertTrue(response.usage().totalTokens() > 0);
        verifyNoInteractions(llm);
    }

    @Test
    void refusesUnsupportedQuestionWithoutCallingModel() {
        var response = service.chat("alice",
                new ChatService.ChatRequest(null, "What is the company's current revenue?", null));

        assertEquals("I could not find that information in the available knowledge base.", response.answer());
        assertTrue(response.sources().isEmpty());
        verifyNoInteractions(llm);
    }

    @Test
    void rejectsInputThatCannotFitConfiguredTokenLimit() {
        properties.setMaxInputTokens(100);
        String question = "annual leave ".repeat(20);

        assertThrows(IllegalArgumentException.class, () -> service.chat("alice",
                new ChatService.ChatRequest("conversation", question, null)));
    }

    @Test
    void blocksLlmCallWhenDailyTokenBudgetWouldBeExceeded() {
        properties.setMaxDailyTokensPerUser(1);

        assertThrows(BudgetExceededException.class, () -> service.chat("alice",
                new ChatService.ChatRequest(null, "How many annual leave days are provided?", null)));

        assertEquals(1, ledger.summary("alice").requests());
        verifyNoInteractions(llm);
    }

    @Test
    void carriesRecentConversationIntoNextTurnWithinHistoryBudget() {
        var first = service.chat("alice",
                new ChatService.ChatRequest("conversation", "How many annual leave days are provided?", null));
        var second = service.chat("alice",
                new ChatService.ChatRequest(first.conversationId(), "How many can be carried forward?", null));

        assertTrue(second.usage().historyTokens() > 0);
        assertEquals(4, memory.all(first.conversationId()).size());
    }
}
