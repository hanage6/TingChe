package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.entity.MaintenanceApply;
import org.example.carmanageapi.repository.MaintenanceApplyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 保养记录控制器
 */
@RestController
@RequestMapping("/maintenance-apply")
public class MaintenanceApplyController {

    @Autowired
    private MaintenanceApplyRepository maintenanceApplyRepository;

    /**
     * 获取所有保养记录（车辆管理员查看）
     */
    @GetMapping
    public Result<List<MaintenanceApply>> list() {
        return Result.success(maintenanceApplyRepository.findAll());
    }

    /**
     * 获取我的保养记录
     */
    @GetMapping("/my/{userId}")
    public Result<List<MaintenanceApply>> myList(@PathVariable Long userId) {
        return Result.success(maintenanceApplyRepository.findByApplyUserId(userId));
    }

    /**
     * 提交保养记录
     */
    @PostMapping
    public Result<MaintenanceApply> create(@RequestBody MaintenanceApply apply) {
        return Result.success(maintenanceApplyRepository.save(apply));
    }
}
