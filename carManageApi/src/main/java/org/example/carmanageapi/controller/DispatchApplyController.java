package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.entity.DispatchApply;
import org.example.carmanageapi.repository.DispatchApplyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 调度申请控制器
 */
@RestController
@RequestMapping("/dispatch-apply")
public class DispatchApplyController {

    @Autowired
    private DispatchApplyRepository dispatchApplyRepository;

    /**
     * 获取所有申请（调度员查看）
     */
    @GetMapping
    public Result<List<DispatchApply>> list() {
        return Result.success(dispatchApplyRepository.findAll());
    }

    /**
     * 获取我的申请
     */
    @GetMapping("/my/{userId}")
    public Result<List<DispatchApply>> myList(@PathVariable Long userId) {
        return Result.success(dispatchApplyRepository.findByApplyUserId(userId));
    }

    /**
     * 提交申请
     */
    @PostMapping
    public Result<DispatchApply> create(@RequestBody DispatchApply apply) {
        apply.setStatus("PENDING");
        return Result.success(dispatchApplyRepository.save(apply));
    }

    /**
     * 审批申请
     */
    @PostMapping("/approve/{id}")
    public Result<DispatchApply> approve(@PathVariable Long id, @RequestBody Map<String, String> params) {
        DispatchApply apply = dispatchApplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("申请不存在"));
        apply.setStatus("APPROVED");
        apply.setApproveTime(LocalDateTime.now());
        apply.setApproveRemark(params.get("remark"));
        apply.setApproverName(params.get("approverName"));
        return Result.success(dispatchApplyRepository.save(apply));
    }

    /**
     * 拒绝申请
     */
    @PostMapping("/reject/{id}")
    public Result<DispatchApply> reject(@PathVariable Long id, @RequestBody Map<String, String> params) {
        DispatchApply apply = dispatchApplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("申请不存在"));
        apply.setStatus("REJECTED");
        apply.setApproveTime(LocalDateTime.now());
        apply.setApproveRemark(params.get("remark"));
        apply.setApproverName(params.get("approverName"));
        return Result.success(dispatchApplyRepository.save(apply));
    }
}
