package org.example.carmanageapi.service;

import org.example.carmanageapi.dto.ai.DashboardInsightResponse;
import org.example.carmanageapi.dto.ai.DispatchAdviceResponse;

public interface AiService {
    DispatchAdviceResponse getDispatchAdvice(Long applyId);
    DashboardInsightResponse getDashboardInsight();
    String chat(String message, String context);
}
