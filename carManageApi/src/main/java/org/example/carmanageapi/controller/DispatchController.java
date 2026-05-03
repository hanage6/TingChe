package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.entity.Dispatch;
import org.example.carmanageapi.service.DispatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车辆调度管理控制器
 */
@RestController
@RequestMapping("/dispatches")
public class DispatchController {

    private final DispatchService dispatchService;
    public DispatchController(DispatchService dispatchService) { this.dispatchService = dispatchService; }

    /**
     * 获取调度记录列表
     */
    @GetMapping
    public Result<List<Dispatch>> list() {
        return Result.success(dispatchService.findAll());
    }

    /**
     * 获取调度详情
     */
    @GetMapping("/{id}")
    public Result<Dispatch> getById(@PathVariable Long id) {
        return dispatchService.findById(id)
                .map(Result::success)
                .orElse(Result.error("调度记录不存在"));
    }

    /**
     * 根据车辆查询调度记录
     */
    @GetMapping("/car/{carId}")
    public Result<List<Dispatch>> getByCarId(@PathVariable Long carId) {
        return Result.success(dispatchService.findByCarId(carId));
    }

    /**
     * 创建调度申请
     */
    @PostMapping
    public Result<Dispatch> create(@RequestBody Dispatch dispatch) {
        return Result.success(dispatchService.save(dispatch));
    }

    /**
     * 更新调度记录
     */
    @PutMapping("/{id}")
    public Result<Dispatch> update(@PathVariable Long id, @RequestBody Dispatch dispatch) {
        return Result.success(dispatchService.update(id, dispatch));
    }

    /**
     * 删除调度记录
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dispatchService.deleteById(id);
        return Result.success();
    }
}
