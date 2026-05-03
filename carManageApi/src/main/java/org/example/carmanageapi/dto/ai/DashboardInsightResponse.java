package org.example.carmanageapi.dto.ai;

public class DashboardInsightResponse {
    private String title;
    private String content;
    private String[] highlights;
    private String[] suggestions;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String[] getHighlights() { return highlights; }
    public void setHighlights(String[] highlights) { this.highlights = highlights; }
    public String[] getSuggestions() { return suggestions; }
    public void setSuggestions(String[] suggestions) { this.suggestions = suggestions; }
}
