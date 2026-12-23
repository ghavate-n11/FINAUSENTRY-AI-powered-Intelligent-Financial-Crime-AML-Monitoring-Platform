package com.finausentry.controller;

import com.finausentry.dto.AiChatRequest;
import com.finausentry.dto.AiChatResponse;
import com.finausentry.dto.ApiResponse;
import com.finausentry.service.AiAssistantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes the AI Financial Intelligence Assistant chatbot endpoint (FR-10).
 */
@RestController
@RequestMapping("/api/v1/ai")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    public AiAssistantController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<AiChatResponse>> chat(@Valid @RequestBody AiChatRequest request) {
        AiChatResponse response = aiAssistantService.askAssistant(request);
        return ResponseEntity.ok(ApiResponse.ok("AI assistant response generated", response));
    }
}
