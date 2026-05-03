package org.example.carmanageapi.dto.ai;

import java.util.List;

public class AiChatResponse {
    private List<Choice> choices;

    public List<Choice> getChoices() { return choices; }
    public void setChoices(List<Choice> choices) { this.choices = choices; }

    public String getContent() {
        if (choices == null || choices.isEmpty()) return "";
        Choice choice = choices.get(0);
        if (choice == null || choice.getMessage() == null) return "";
        return choice.getMessage().getContent();
    }

    public static class Choice {
        private AiChatMessage message;
        public AiChatMessage getMessage() { return message; }
        public void setMessage(AiChatMessage message) { this.message = message; }
    }
}
