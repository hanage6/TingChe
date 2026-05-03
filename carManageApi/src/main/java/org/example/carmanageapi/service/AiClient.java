package org.example.carmanageapi.service;

import org.example.carmanageapi.dto.ai.AiChatMessage;
import java.util.List;

public interface AiClient {
    String chat(List<AiChatMessage> messages);
    boolean isAvailable();
}
