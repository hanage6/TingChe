package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.dto.ai.DashboardInsightResponse;
import org.example.carmanageapi.dto.ai.DispatchAdviceResponse;
import org.example.carmanageapi.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;

    @Autowired
    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/dispatch-advice/{applyId}")
    public Result<DispatchAdviceResponse> getDispatchAdvice(@PathVariable Long applyId) {
        return Result.success(aiService.getDispatchAdvice(applyId));
    }

    @GetMapping("/dashboard-insight")
    public Result<DashboardInsightResponse> getDashboardInsight() {
        return Result.success(aiService.getDashboardInsight());
    }

    @PostMapping("/chat")
    public Result<Map<String, String>> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String context = request.getOrDefault("context", "");
        String response = aiService.chat(message, context);
        Map<String, String> result = new HashMap<>();
        result.put("response", response);
        return Result.success(result);
    }
}
