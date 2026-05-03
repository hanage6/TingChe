package org.example.carmanageapi.service.impl;

import com.alibaba.fastjson.JSON;
import org.example.carmanageapi.config.AiProperties;
import org.example.carmanageapi.dto.ai.AiChatMessage;
import org.example.carmanageapi.dto.ai.AiChatRequest;
import org.example.carmanageapi.dto.ai.AiChatResponse;
import org.example.carmanageapi.service.AiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class OpenAiClient implements AiClient {

    private final AiProperties aiProperties;
    private final RestTemplate restTemplate;

    @Autowired
    public OpenAiClient(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(aiProperties.getConnectTimeout());
        factory.setReadTimeout(aiProperties.getReadTimeout());
        this.restTemplate = new RestTemplate(factory);
    }

    @Override
    public String chat(List<AiChatMessage> messages) {
        if (!isAvailable()) {
            throw new RuntimeException("AI服务未配置，请在application.properties中配置ai.apiKey");
        }

        AiChatRequest request = new AiChatRequest();
        request.setModel(aiProperties.getModel());
        request.setMessages(messages);
        request.setTemperature(aiProperties.getTemperature());
        request.setMaxTokens(aiProperties.getMaxTokens());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        HttpEntity<AiChatRequest> entity = new HttpEntity<>(request, headers);

        String url = aiProperties.getBaseUrl().replaceAll("/$", "") + "/v1/chat/completions";

        ResponseEntity<String> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            entity,
            String.class
        );

        AiChatResponse chatResponse = JSON.parseObject(response.getBody(), AiChatResponse.class);
        return chatResponse.getContent();
    }

    @Override
    public boolean isAvailable() {
        return aiProperties.isEnabled() && aiProperties.getApiKey() != null && !aiProperties.getApiKey().isEmpty();
    }
}
