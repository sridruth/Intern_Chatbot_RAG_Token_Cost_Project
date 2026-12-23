package com.example.policybot;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ChatService chatService;
    private final UserRateLimiter rateLimiter;

    public ChatController(ChatService chatService, UserRateLimiter rateLimiter) {
        this.chatService = chatService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatService.ChatResponse> chat(
            @Valid @RequestBody ChatBody body,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            HttpServletRequest request) {
        String user = userId == null || userId.isBlank() ? request.getRemoteAddr() : userId.trim();
        if (!rateLimiter.allow(user)) throw new RateLimitExceededException("Request rate limit exceeded. Try again shortly.");
        return ResponseEntity.ok(chatService.chat(user,
                new ChatService.ChatRequest(body.conversationId(), body.message(), body.mode())));
    }

    @GetMapping("/conversations/{id}")
    public List<ConversationMemory.Message> history(@PathVariable String id) {
        return chatService.history(id);
    }

    @DeleteMapping("/conversations/{id}")
    public ResponseEntity<Void> clear(@PathVariable String id) {
        chatService.clear(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usage")
    public UsageLedger.UsageSummary usage(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            HttpServletRequest request) {
        String user = userId == null || userId.isBlank() ? request.getRemoteAddr() : userId.trim();
        return chatService.usage(user);
    }

    public record ChatBody(String conversationId,
                           @NotBlank @Size(max = 2000) String message,
                           String mode) { }
}
