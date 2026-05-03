package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.dto.PermissionCheckRequest;
import org.example.carmanageapi.entity.UserSpecialPermission;
import org.example.carmanageapi.service.UserIdAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UserID 鉴权接口控制器
 * 提供权限验证、黑名单检查等接口
 */
@RestController
@RequestMapping("/auth/userid")
public class UserIdAuthController {

    @Autowired
    private UserIdAuthService userIdAuthService;

    /**
     * 检查用户是否有指定权限
     */
    @PostMapping("/check-permission")
    public Result<Boolean> checkPermission(@RequestBody PermissionCheckRequest request) {
        boolean hasPermission = userIdAuthService.hasPermission(
                request.getUserId(),
                request.getPermission(),
                request.getRolePermissions() != null ? request.getRolePermissions() : List.of()
        );
        return Result.success(hasPermission);
    }

    /**
     * 获取用户的完整鉴权信息
     */
    @GetMapping("/info/{userId}")
    public Result<Map<String, Object>> getAuthInfo(@PathVariable Long userId) {
        Map<String, Object> authInfo = new HashMap<>();

        // 基本鉴权信息
        authInfo.put("userId", userId);
        authInfo.put("isSystemAdmin", userIdAuthService.isSystemAdmin(userId));
        authInfo.put("isBlacklisted", userIdAuthService.isBlacklisted(userId));

        // 特殊权限配置
        UserSpecialPermission specialPerm = userIdAuthService.getUserSpecialPermission(userId);
        if (specialPerm != null) {
            authInfo.put("hasSpecialPermission", true);
            authInfo.put("specialPermissions", specialPerm.getSpecialPermissions());
            authInfo.put("forbiddenPermissions", specialPerm.getForbiddenPermissions());
        } else {
            authInfo.put("hasSpecialPermission", false);
            authInfo.put("specialPermissions", List.of());
            authInfo.put("forbiddenPermissions", List.of());
        }

        // 黑名单信息
        var blacklist = userIdAuthService.getBlacklistInfo(userId);
        if (blacklist != null) {
            authInfo.put("blacklistReason", blacklist.getReason());
            authInfo.put("blacklistExpiryTime", blacklist.getExpiryTime());
        }

        return Result.success(authInfo);
    }

    /**
     * 批量检查多个权限
     */
    @PostMapping("/check-permissions")
    public Result<Map<String, Boolean>> checkPermissions(@RequestBody Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        @SuppressWarnings("unchecked")
        List<String> permissions = (List<String>) request.get("permissions");
        @SuppressWarnings("unchecked")
        List<String> rolePermissions = (List<String>) request.getOrDefault("rolePermissions", List.of());

        Map<String, Boolean> result = new HashMap<>();
        for (String perm : permissions) {
            result.put(perm, userIdAuthService.hasPermission(userId, perm, rolePermissions));
        }
        return Result.success(result);
    }

    /**
     * 获取用户最终权限列表
     */
    @GetMapping("/permissions/{userId}")
    public Result<List<String>> getUserPermissions(
            @PathVariable Long userId,
            @RequestParam(required = false) List<String> rolePermissions
    ) {
        List<String> finalPermissions = userIdAuthService.getUserFinalPermissions(
                userId,
                rolePermissions != null ? rolePermissions : List.of()
        );
        return Result.success(finalPermissions);
    }
}
