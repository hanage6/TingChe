package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.entity.Car;
import org.example.carmanageapi.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 车辆管理控制器
 */
@RestController
@RequestMapping("/cars")
public class CarController {

    private final CarService carService;

    @Autowired
    public CarController(CarService carService) { this.carService = carService; }

    /**
     * 获取车辆列表
     */
    @GetMapping
    public Result<List<Car>> list() {
        try {
            List<Car> cars = carService.findAll();
            return Result.success(cars);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * 获取车辆详情
     */
    @GetMapping("/{id}")
    public Result<Car> getById(@PathVariable Long id) {
        return carService.findById(id)
                .map(Result::success)
                .orElse(Result.error("车辆不存在"));
    }

    /**
     * 根据状态查询车辆
     */
    @GetMapping("/status/{status}")
    public Result<List<Car>> getByStatus(@PathVariable Integer status) {
        return Result.success(carService.findByStatus(status));
    }

    /**
     * 创建车辆
     */
    @PostMapping
    public Result<Car> create(@RequestBody Car car) {
        if (carService.existsByCarNumber(car.getCarNumber())) {
            return Result.error("车牌号已存在");
        }
        // 自动计算下次保养公里数
        if (car.getMileage() != null && car.getNextMaintenanceMileage() == null) {
            Integer interval = car.getMaintenanceInterval() != null ? car.getMaintenanceInterval() : 5000;
            car.setNextMaintenanceMileage(car.getMileage().add(new BigDecimal(interval)));
        }
        return Result.success(carService.save(car));
    }

    /**
     * 更新车辆
     */
    @PutMapping("/{id}")
    public Result<Car> update(@PathVariable Long id, @RequestBody Car car) {
        return Result.success(carService.update(id, car));
    }

    /**
     * 删除车辆
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carService.deleteById(id);
        return Result.success();
    }

    /**
     * 更新车辆公里数
     */
    @PostMapping("/{id}/update-mileage")
    public Result<Car> updateMileage(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Car car = carService.findById(id)
                .orElseThrow(() -> new RuntimeException("车辆不存在"));

        BigDecimal newMileage = new BigDecimal(params.get("mileage").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";

        // 验证公里数不能小于当前值
        if (car.getMileage() != null && newMileage.compareTo(car.getMileage()) < 0) {
            return Result.error("新公里数不能小于当前公里数");
        }

        car.setMileage(newMileage);

        // 自动计算下次保养公里数
        if (car.getNextMaintenanceMileage() == null) {
            Integer interval = car.getMaintenanceInterval() != null ? car.getMaintenanceInterval() : 5000;
            car.setNextMaintenanceMileage(newMileage.add(new BigDecimal(interval)));
        }

        Car updated = carService.save(car);
        return Result.success(updated);
    }

    /**
     * 完成保养，更新公里数
     */
    @PostMapping("/{id}/complete-maintenance")
    public Result<Car> completeMaintenance(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Car car = carService.findById(id)
                .orElseThrow(() -> new RuntimeException("车辆不存在"));

        BigDecimal currentMileage = new BigDecimal(params.get("mileage").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";

        // 更新上次保养公里数
        car.setLastMaintenanceMileage(currentMileage);

        // 计算下次保养公里数（当前公里数 + 保养间隔）
        Integer interval = car.getMaintenanceInterval() != null ? car.getMaintenanceInterval() : 5000;
        car.setNextMaintenanceMileage(currentMileage.add(new BigDecimal(interval)));

        // 更新当前公里数
        car.setMileage(currentMileage);

        Car updated = carService.save(car);
        return Result.success(updated);
    }

    /**
     * 获取需要保养提醒的车辆列表
     */
    @GetMapping("/maintenance/reminders")
    public Result<List<Map<String, Object>>> getMaintenanceReminders() {
        List<Car> cars = carService.findAll();
        List<Map<String, Object>> reminders = cars.stream()
                .filter(car -> {
                    if (car.getMileage() == null || car.getNextMaintenanceMileage() == null) {
                        return false;
                    }
                    // 剩余保养公里数小于1000公里时提醒
                    BigDecimal remaining = car.getNextMaintenanceMileage().subtract(car.getMileage());
                    return remaining.compareTo(new BigDecimal(1000)) <= 0;
                })
                .map(car -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("carId", car.getCarId());
                    item.put("carNumber", car.getCarNumber());
                    item.put("brand", car.getBrand());
                    item.put("model", car.getModel());
                    item.put("currentMileage", car.getMileage());
                    item.put("nextMaintenanceMileage", car.getNextMaintenanceMileage());
                    item.put("remainingMileage", car.getNextMaintenanceMileage().subtract(car.getMileage()));
                    item.put("maintenanceInterval", car.getMaintenanceInterval());
                    return item;
                })
                .toList();

        return Result.success(reminders);
    }
}
