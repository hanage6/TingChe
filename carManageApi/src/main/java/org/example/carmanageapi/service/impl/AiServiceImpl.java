package org.example.carmanageapi.service.impl;

import org.example.carmanageapi.dto.ai.AiChatMessage;
import org.example.carmanageapi.dto.ai.DashboardInsightResponse;
import org.example.carmanageapi.dto.ai.DispatchAdviceResponse;
import org.example.carmanageapi.entity.Car;
import org.example.carmanageapi.entity.DispatchApply;
import org.example.carmanageapi.repository.CarRepository;
import org.example.carmanageapi.repository.DispatchApplyRepository;
import org.example.carmanageapi.repository.UserRepository;
import org.example.carmanageapi.service.AiClient;
import org.example.carmanageapi.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiServiceImpl implements AiService {

    private final AiClient aiClient;
    private final DispatchApplyRepository dispatchApplyRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;

    @Autowired
    public AiServiceImpl(AiClient aiClient,
                         DispatchApplyRepository dispatchApplyRepository,
                         CarRepository carRepository,
                         UserRepository userRepository) {
        this.aiClient = aiClient;
        this.dispatchApplyRepository = dispatchApplyRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DispatchAdviceResponse getDispatchAdvice(Long applyId) {
        DispatchApply apply = dispatchApplyRepository.findById(applyId)
                .orElseThrow(() -> new RuntimeException("申请不存在"));

        if (!aiClient.isAvailable()) {
            return buildMockDispatchAdvice(apply);
        }

        String prompt = buildDispatchAdvicePrompt(apply);
        List<AiChatMessage> messages = new ArrayList<>();
        messages.add(new AiChatMessage("system",
                "你是车辆管理系统的智能审批助手。请根据提供的数据，从车辆保养状态、申请人用车频率、时间冲突等维度分析，给出审批建议。" +
                "请用JSON格式返回，字段包括：summary(摘要)、advice(详细建议)、riskLevel(风险等级:LOW/MEDIUM/HIGH)、" +
                "suggestedAction(建议操作)、hasMaintenanceWarning(保养警告)、hasFrequencyWarning(频率警告)、hasConflictWarning(冲突警告)"));
        messages.add(new AiChatMessage("user", prompt));

        try {
            String response = aiClient.chat(messages);
            return parseDispatchAdviceResponse(response, apply);
        } catch (Exception e) {
            return buildMockDispatchAdvice(apply);
        }
    }

    @Override
    public DashboardInsightResponse getDashboardInsight() {
        long totalCars = carRepository.count();
        long totalUsers = userRepository.count();
        long totalApplies = dispatchApplyRepository.count();
        long pendingApplies = dispatchApplyRepository.findByStatus("PENDING").size();
        List<Car> cars = carRepository.findAll();

        long maintenanceWarnings = cars.stream()
                .filter(car -> {
                    if (car.getMileage() == null || car.getNextMaintenanceMileage() == null) return false;
                    BigDecimal remaining = car.getNextMaintenanceMileage().subtract(car.getMileage());
                    return remaining.compareTo(new BigDecimal(1000)) <= 0;
                })
                .count();

        if (!aiClient.isAvailable()) {
            return buildMockDashboardInsight(totalCars, totalUsers, totalApplies, pendingApplies, maintenanceWarnings);
        }

        String prompt = String.format(
                "请分析以下车辆管理系统数据并生成运营洞察报告：\n" +
                "- 车辆总数: %d\n" +
                "- 用户总数: %d\n" +
                "- 调度申请总数: %d\n" +
                "- 待审批申请: %d\n" +
                "- 保养预警车辆: %d\n" +
                "请用JSON格式返回，字段包括：title(报告标题)、content(分析报告正文)、highlights(关键亮点数组)、suggestions(优化建议数组)",
                totalCars, totalUsers, totalApplies, pendingApplies, maintenanceWarnings
        );

        List<AiChatMessage> messages = new ArrayList<>();
        messages.add(new AiChatMessage("system",
                "你是车辆管理系统的数据分析专家。请根据系统运营数据生成简洁、有价值的洞察报告。用中文回答。"));
        messages.add(new AiChatMessage("user", prompt));

        try {
            String response = aiClient.chat(messages);
            return parseDashboardInsightResponse(response);
        } catch (Exception e) {
            return buildMockDashboardInsight(totalCars, totalUsers, totalApplies, pendingApplies, maintenanceWarnings);
        }
    }

    @Override
    public String chat(String message, String context) {
        if (!aiClient.isAvailable()) {
            return "【演示模式】AI助手尚未配置API密钥。请在application.properties中配置ai.apiKey后使用真实AI能力。\n\n" +
                   "您可以尝试询问以下问题：\n" +
                   "- 本月车辆使用情况如何？\n" +
                   "- 哪些车辆需要保养？\n" +
                   "- 帮我查看最近的调度申请";
        }

        List<AiChatMessage> messages = new ArrayList<>();
        messages.add(new AiChatMessage("system",
                "你是车辆管理系统的智能助手。你可以帮助用户查询车辆信息、分析用车数据、提供保养建议等。\n" +
                "系统上下文信息：" + context));
        messages.add(new AiChatMessage("user", message));

        return aiClient.chat(messages);
    }

    private String buildDispatchAdvicePrompt(DispatchApply apply) {
        StringBuilder sb = new StringBuilder();
        sb.append("请分析以下调度申请并给出审批建议：\n\n");
        sb.append("【申请信息】\n");
        sb.append("- 申请人：").append(apply.getApplyUsername()).append("\n");
        sb.append("- 申请车辆：").append(apply.getCarName()).append("\n");
        sb.append("- 用车时间：").append(formatTime(apply.getStartTime())).append(" 至 ").append(formatTime(apply.getEndTime())).append("\n");
        sb.append("- 目的地：").append(apply.getLocation()).append("\n");
        sb.append("- 用车缘由：").append(apply.getReason()).append("\n\n");

        if (apply.getCarName() != null) {
            Car car = carRepository.findByCarNumber(apply.getCarName());
            if (car != null) {
                sb.append("【车辆状态】\n");
                sb.append("- 车牌号：").append(car.getCarNumber()).append("\n");
                sb.append("- 品牌型号：").append(car.getBrand()).append(" ").append(car.getModel()).append("\n");
                sb.append("- 当前里程：").append(car.getMileage()).append(" km\n");
                sb.append("- 下次保养里程：").append(car.getNextMaintenanceMileage()).append(" km\n");
                if (car.getMileage() != null && car.getNextMaintenanceMileage() != null) {
                    BigDecimal remaining = car.getNextMaintenanceMileage().subtract(car.getMileage());
                    sb.append("- 剩余保养里程：").append(remaining).append(" km\n");
                }
                sb.append("\n");
            }
        }

        List<DispatchApply> userApplies = dispatchApplyRepository.findByApplyUserId(apply.getApplyUserId());
        long recentCount = userApplies.stream()
                .filter(a -> a.getCreateTime() != null &&
                        a.getCreateTime().isAfter(LocalDateTime.now().minusDays(30)))
                .count();
        sb.append("【申请人近30天用车情况】\n");
        sb.append("- 申请次数：").append(recentCount).append(" 次\n\n");

        if (apply.getStartTime() != null && apply.getEndTime() != null) {
            List<DispatchApply> allApplies = dispatchApplyRepository.findAll();
            long conflictCount = allApplies.stream()
                    .filter(a -> !a.getApplyId().equals(apply.getApplyId()))
                    .filter(a -> "APPROVED".equals(a.getStatus()))
                    .filter(a -> {
                        if (a.getStartTime() == null || a.getEndTime() == null) return false;
                        return apply.getStartTime().isBefore(a.getEndTime()) &&
                               apply.getEndTime().isAfter(a.getStartTime());
                    })
                    .count();
            sb.append("【时间冲突检测】\n");
            sb.append("- 同时段已批准申请数：").append(conflictCount).append("\n");
        }

        return sb.toString();
    }

    private DispatchAdviceResponse buildMockDispatchAdvice(DispatchApply apply) {
        DispatchAdviceResponse response = new DispatchAdviceResponse();

        boolean maintenanceWarning = false;
        if (apply.getCarName() != null) {
            Car car = carRepository.findByCarNumber(apply.getCarName());
            if (car != null && car.getMileage() != null && car.getNextMaintenanceMileage() != null) {
                BigDecimal remaining = car.getNextMaintenanceMileage().subtract(car.getMileage());
                maintenanceWarning = remaining.compareTo(new BigDecimal(1000)) <= 0;
            }
        }

        List<DispatchApply> userApplies = dispatchApplyRepository.findByApplyUserId(apply.getApplyUserId());
        long recentCount = userApplies.stream()
                .filter(a -> a.getCreateTime() != null &&
                        a.getCreateTime().isAfter(LocalDateTime.now().minusDays(30)))
                .count();
        boolean frequencyWarning = recentCount > 5;

        response.setHasMaintenanceWarning(maintenanceWarning);
        response.setHasFrequencyWarning(frequencyWarning);
        response.setHasConflictWarning(false);

        StringBuilder summary = new StringBuilder();
        summary.append("申请人 ").append(apply.getApplyUsername()).append(" 申请使用 ").append(apply.getCarName());
        summary.append(" 前往 ").append(apply.getLocation()).append("。");

        StringBuilder advice = new StringBuilder();
        if (maintenanceWarning) {
            advice.append("该车已接近或超过保养里程，建议先完成保养再派车。");
            response.setRiskLevel("HIGH");
        } else if (frequencyWarning) {
            advice.append("申请人近30天用车次数较多（").append(recentCount).append("次），建议关注用车合理性。");
            response.setRiskLevel("MEDIUM");
        } else {
            advice.append("车辆状态正常，申请人用车频率在正常范围内，未发现明显风险。");
            response.setRiskLevel("LOW");
        }

        response.setSummary(summary.toString());
        response.setAdvice(advice.toString());
        response.setSuggestedAction(maintenanceWarning ? "建议先安排保养，再审批通过" : "建议正常审批");

        return response;
    }

    private DashboardInsightResponse buildMockDashboardInsight(long totalCars, long totalUsers,
                                                                  long totalApplies, long pendingApplies,
                                                                  long maintenanceWarnings) {
        DashboardInsightResponse response = new DashboardInsightResponse();
        response.setTitle("车辆运营数据洞察报告");

        StringBuilder content = new StringBuilder();
        content.append("当前系统共有 ").append(totalCars).append(" 辆车、")
               .append(totalUsers).append(" 名用户。");
        content.append("本月累计调度申请 ").append(totalApplies).append(" 条，")
               .append("其中待审批 ").append(pendingApplies).append(" 条。");
        if (maintenanceWarnings > 0) {
            content.append("目前有 ").append(maintenanceWarnings).append(" 辆车需要关注保养。");
        }
        response.setContent(content.toString());

        List<String> highlights = new ArrayList<>();
        if (totalApplies > 0) {
            highlights.add("调度申请活跃，系统使用频率正常");
        }
        if (pendingApplies > 0) {
            highlights.add("有 " + pendingApplies + " 条申请待审批，请及时处理");
        }
        if (maintenanceWarnings > 0) {
            highlights.add(maintenanceWarnings + " 辆车临近保养，建议提前安排");
        }
        response.setHighlights(highlights.toArray(new String[0]));

        List<String> suggestions = new ArrayList<>();
        suggestions.add("建议建立定期保养提醒机制，避免车辆超期保养");
        suggestions.add("关注高频用车人员，合理分配车辆资源");
        if (pendingApplies > 3) {
            suggestions.add("待审批申请积压较多，建议优化审批流程");
        }
        response.setSuggestions(suggestions.toArray(new String[0]));

        return response;
    }

    private DispatchAdviceResponse parseDispatchAdviceResponse(String json, DispatchApply apply) {
        try {
            json = json.replaceAll("(?s)<code>.*?```json\\s*", "").replaceAll("(?s)</code>.*", "");
            json = json.replaceAll("^\\s*```json\\s*", "").replaceAll("\\s*```\\s*$", "");

            int start = json.indexOf("{");
            int end = json.lastIndexOf("}");
            if (start >= 0 && end > start) {
                json = json.substring(start, end + 1);
            }

            return com.alibaba.fastjson.JSON.parseObject(json, DispatchAdviceResponse.class);
        } catch (Exception e) {
            return buildMockDispatchAdvice(apply);
        }
    }

    private DashboardInsightResponse parseDashboardInsightResponse(String json) {
        try {
            json = json.replaceAll("(?s)<code>.*?```json\\s*", "").replaceAll("(?s)</code>.*", "");
            json = json.replaceAll("^\\s*```json\\s*", "").replaceAll("\\s*```\\s*$", "");

            int start = json.indexOf("{");
            int end = json.lastIndexOf("}");
            if (start >= 0 && end > start) {
                json = json.substring(start, end + 1);
            }

            return com.alibaba.fastjson.JSON.parseObject(json, DashboardInsightResponse.class);
        } catch (Exception e) {
            return buildMockDashboardInsight(0, 0, 0, 0, 0);
        }
    }

    private String formatTime(LocalDateTime time) {
        if (time == null) return "未设置";
        return time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
