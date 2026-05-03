package org.example.carmanageapi.dto.ai;

import java.util.List;

public class AiChatRequest {
    private String model;
    private List<AiChatMessage> messages;
    private Double temperature;
    private Integer maxTokens;

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public List<AiChatMessage> getMessages() { return messages; }
    public void setMessages(List<AiChatMessage> messages) { this.messages = messages; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Integer getMaxTokens() { return maxTokens; }
    public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
}
