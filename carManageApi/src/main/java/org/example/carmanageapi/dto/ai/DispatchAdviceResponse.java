package org.example.carmanageapi.dto.ai;

public class DispatchAdviceResponse {
    private String summary;
    private String advice;
    private String riskLevel;
    private String suggestedAction;
    private boolean hasMaintenanceWarning;
    private boolean hasFrequencyWarning;
    private boolean hasConflictWarning;

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getAdvice() { return advice; }
    public void setAdvice(String advice) { this.advice = advice; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getSuggestedAction() { return suggestedAction; }
    public void setSuggestedAction(String suggestedAction) { this.suggestedAction = suggestedAction; }
    public boolean isHasMaintenanceWarning() { return hasMaintenanceWarning; }
    public void setHasMaintenanceWarning(boolean hasMaintenanceWarning) { this.hasMaintenanceWarning = hasMaintenanceWarning; }
    public boolean isHasFrequencyWarning() { return hasFrequencyWarning; }
    public void setHasFrequencyWarning(boolean hasFrequencyWarning) { this.hasFrequencyWarning = hasFrequencyWarning; }
    public boolean isHasConflictWarning() { return hasConflictWarning; }
    public void setHasConflictWarning(boolean hasConflictWarning) { this.hasConflictWarning = hasConflictWarning; }
}
