package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.entity.Maintenance;
import org.example.carmanageapi.service.MaintenanceService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 维修保养管理控制器
 */
@RestController
@RequestMapping("/maintenances")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    public MaintenanceController(MaintenanceService maintenanceService) { this.maintenanceService = maintenanceService; }

    /**
     * 获取保养记录列表（支持条件查询）
     */
    @GetMapping
    public Result<List<Maintenance>> list(
            @RequestParam(required = false) Long carId,
            @RequestParam(required = false) String maintenanceType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<Maintenance> list = maintenanceService.findByConditions(carId, maintenanceType, startDate, endDate);
        return Result.success(list);
    }

    /**
     * 获取保养详情
     */
    @GetMapping("/{id}")
    public Result<Maintenance> getById(@PathVariable Long id) {
        return maintenanceService.findById(id)
                .map(Result::success)
                .orElse(Result.error("保养记录不存在"));
    }

    /**
     * 根据车辆查询保养记录
     */
    @GetMapping("/car/{carId}")
    public Result<List<Maintenance>> getByCarId(@PathVariable Long carId) {
        return Result.success(maintenanceService.findByCarId(carId));
    }

    /**
     * 创建保养记录 - 使用Map接收避免类型转换问题
     */
    @PostMapping
    public Result<Maintenance> create(@RequestBody Map<String, Object> data) {
        try {
            System.out.println("接收到的原始数据: " + data);

            Maintenance maintenance = new Maintenance();

            // 基础字段
            Object carId = data.get("carId");
            if (carId != null) {
                maintenance.setCarId(Long.valueOf(carId.toString()));
            }

            maintenance.setMaintenanceType((String) data.get("maintenanceType"));
            maintenance.setMaintenanceContent((String) data.get("maintenanceContent"));
            maintenance.setServiceProvider((String) data.get("serviceProvider"));
            maintenance.setContactPerson((String) data.get("contactPerson"));
            maintenance.setContactPhone((String) data.get("contactPhone"));
            maintenance.setRemark((String) data.get("remark"));

            // 数字字段
            Object cost = data.get("cost");
            if (cost != null) {
                maintenance.setCost(new BigDecimal(cost.toString()));
            }
            Object costParts = data.get("costParts");
            if (costParts != null) {
                maintenance.setCostParts(new BigDecimal(costParts.toString()));
            }
            Object costLabor = data.get("costLabor");
            if (costLabor != null) {
                maintenance.setCostLabor(new BigDecimal(costLabor.toString()));
            }
            Object mileage = data.get("mileage");
            if (mileage != null) {
                maintenance.setMileage(new BigDecimal(mileage.toString()));
            }
            Object nextMileage = data.get("nextMaintenanceMileage");
            if (nextMileage != null) {
                maintenance.setNextMaintenanceMileage(new BigDecimal(nextMileage.toString()));
            }

            // 状态
            Object status = data.get("status");
            if (status != null) {
                maintenance.setStatus(Integer.valueOf(status.toString()));
            } else {
                maintenance.setStatus(1);
            }

            // 日期字段
            String maintenanceDate = (String) data.get("maintenanceDate");
            if (maintenanceDate != null && !maintenanceDate.isEmpty()) {
                try {
                    if (maintenanceDate.contains("T")) {
                        maintenanceDate = maintenanceDate.substring(0, 10);
                    }
                    maintenance.setMaintenanceDate(LocalDate.parse(maintenanceDate, DateTimeFormatter.ISO_LOCAL_DATE));
                } catch (Exception e) {
                    maintenance.setMaintenanceDate(LocalDate.now());
                }
            } else {
                maintenance.setMaintenanceDate(LocalDate.now());
            }

            String nextDate = (String) data.get("nextMaintenanceDate");
            if (nextDate != null && !nextDate.isEmpty()) {
                try {
                    if (nextDate.contains("T")) {
                        nextDate = nextDate.substring(0, 10);
                    }
                    maintenance.setNextMaintenanceDate(LocalDate.parse(nextDate, DateTimeFormatter.ISO_LOCAL_DATE));
                } catch (Exception e) {
                    // 忽略
                }
            }

            Maintenance saved = maintenanceService.save(maintenance);
            System.out.println("保存成功，ID: " + saved.getMaintenanceId());
            return Result.success(saved);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("保存失败: " + e.getMessage());
        }
    }

    /**
     * 更新保养记录
     */
    @PutMapping("/{id}")
    public Result<Maintenance> update(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        try {
            data.put("maintenanceId", id);
            Result<Maintenance> result = create(data);
            if (result.getCode() != 200) {
                return result;
            }
            return Result.success(maintenanceService.update(id, result.getData()));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除保养记录
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        maintenanceService.deleteById(id);
        return Result.success();
    }
}
