package org.example.carmanageapi.service;

import org.example.carmanageapi.entity.UserSpecialPermission;
import org.example.carmanageapi.entity.UserBlacklist;

import java.util.List;

/**
 * UserID 鉴权服务接口
 * 基于用户ID的权限验证、黑名单管理
 */
public interface UserIdAuthService {

    /**
     * 检查用户是否在黑名单中
     * @param userId 用户ID
     * @return true-在黑名单中 false-不在
     */
    boolean isBlacklisted(Long userId);

    /**
     * 获取用户黑名单信息
     */
    UserBlacklist getBlacklistInfo(Long userId);

    /**
     * 检查用户是否是系统管理员
     * @param userId 用户ID
     * @return true-是系统管理员
     */
    boolean isSystemAdmin(Long userId);

    /**
     * 获取用户特殊权限配置
     */
    UserSpecialPermission getUserSpecialPermission(Long userId);

    /**
     * 获取用户的最终权限列表（合并角色权限和特殊权限）
     * @param userId 用户ID
     * @param rolePermissions 角色权限列表
     * @return 最终权限列表
     */
    List<String> getUserFinalPermissions(Long userId, List<String> rolePermissions);

    /**
     * 检查用户是否拥有指定权限
     * @param userId 用户ID
     * @param permission 权限标识
     * @param rolePermissions 角色权限列表
     * @return true-有权限
     */
    boolean hasPermission(Long userId, String permission, List<String> rolePermissions);

    /**
     * 检查用户是否被禁止使用某个权限
     * @param userId 用户ID
     * @param permission 权限标识
     * @return true-被禁止
     */
    boolean isPermissionForbidden(Long userId, String permission);
}
