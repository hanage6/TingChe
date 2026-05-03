package org.example.carmanageapi.service.impl;

import org.example.carmanageapi.entity.UserBlacklist;
import org.example.carmanageapi.entity.UserSpecialPermission;
import org.example.carmanageapi.repository.UserBlacklistRepository;
import org.example.carmanageapi.repository.UserSpecialPermissionRepository;
import org.example.carmanageapi.service.UserIdAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * UserID 鉴权服务实现类
 */
@Service
public class UserIdAuthServiceImpl implements UserIdAuthService {

    @Autowired
    private UserBlacklistRepository blacklistRepository;

    @Autowired
    private UserSpecialPermissionRepository specialPermissionRepository;

    /**
     * 所有权限列表（用于all权限）
     */
    private static final List<String> ALL_PERMISSIONS = List.of(
            "dashboard", "users", "cars", "maintenance", "dispatch",
            "dispatch-apply", "maintenance-apply",
            "roles", "profile", "settings"
    );

    @Override
    public boolean isBlacklisted(Long userId) {
        if (userId == null) return false;

        var blacklistOpt = blacklistRepository.findByUserIdAndStatus(userId, 1);
        if (blacklistOpt.isPresent()) {
            var blacklist = blacklistOpt.get();
            // 检查是否过期：过期时间为空 或 过期时间晚于当前时间
            return blacklist.getExpiryTime() == null ||
                   blacklist.getExpiryTime().isAfter(LocalDateTime.now());
        }
        return false;
    }

    @Override
    public UserBlacklist getBlacklistInfo(Long userId) {
        return blacklistRepository.findByUserIdAndStatus(userId, 1).orElse(null);
    }

    @Override
    public boolean isSystemAdmin(Long userId) {
        if (userId == null) return false;
        return specialPermissionRepository.existsByUserIdAndIsSystemAdminAndStatus(userId, 1, 1);
    }

    @Override
    public UserSpecialPermission getUserSpecialPermission(Long userId) {
        return specialPermissionRepository.findByUserIdAndStatus(userId, 1).orElse(null);
    }

    @Override
    public List<String> getUserFinalPermissions(Long userId, List<String> rolePermissions) {
        // 1. 系统管理员拥有所有权限
        if (isSystemAdmin(userId)) {
            return new ArrayList<>(ALL_PERMISSIONS);
        }

        // 2. 获取用户特殊权限配置
        var specialPerm = getUserSpecialPermission(userId);
        Set<String> finalPermissions = new HashSet<>();

        if (specialPerm != null) {
            List<String> specialPermissions = specialPerm.getSpecialPermissions();
            if (specialPermissions != null && !specialPermissions.isEmpty()) {
                // 3. 如果有all权限，赋予所有权限
                if (specialPermissions.contains("all")) {
                    finalPermissions.addAll(ALL_PERMISSIONS);
                } else {
                    // 4. 否则使用特殊权限列表
                    finalPermissions.addAll(specialPermissions);
                }
            } else {
                // 5. 没有特殊权限配置，使用角色权限
                finalPermissions.addAll(rolePermissions);
            }
        } else {
            // 6. 没有特殊权限配置，使用角色权限
            finalPermissions.addAll(rolePermissions);
        }

        // 7. 移除被禁止的权限
        if (specialPerm != null && specialPerm.getForbiddenPermissions() != null) {
            finalPermissions.removeAll(specialPerm.getForbiddenPermissions());
        }

        return new ArrayList<>(finalPermissions);
    }

    @Override
    public boolean hasPermission(Long userId, String permission, List<String> rolePermissions) {
        // 1. 系统管理员直接通过
        if (isSystemAdmin(userId)) {
            return true;
        }

        // 2. 检查是否被禁止
        if (isPermissionForbidden(userId, permission)) {
            return false;
        }

        // 3. 获取最终权限列表
        List<String> finalPermissions = getUserFinalPermissions(userId, rolePermissions);
        return finalPermissions.contains(permission);
    }

    @Override
    public boolean isPermissionForbidden(Long userId, String permission) {
        var specialPerm = getUserSpecialPermission(userId);
        if (specialPerm != null && specialPerm.getForbiddenPermissions() != null) {
            return specialPerm.getForbiddenPermissions().contains(permission);
        }
        return false;
    }
}
