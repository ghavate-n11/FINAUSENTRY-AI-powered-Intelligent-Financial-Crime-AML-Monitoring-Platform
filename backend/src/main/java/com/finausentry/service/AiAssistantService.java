package com.finausentry.service;

import com.finausentry.dto.AiChatRequest;
import com.finausentry.dto.AiChatResponse;

public interface AiAssistantService {
    AiChatResponse askAssistant(AiChatRequest request);
}
