package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.UserSpecialPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户特殊权限配置Repository
 */
@Repository
public interface UserSpecialPermissionRepository extends JpaRepository<UserSpecialPermission, Long> {

    /**
     * 根据用户ID查询特殊权限配置
     */
    Optional<UserSpecialPermission> findByUserIdAndStatus(Long userId, Integer status);

    /**
     * 根据用户ID查询（包含禁用状态）
     */
    Optional<UserSpecialPermission> findByUserId(Long userId);

    /**
     * 检查用户是否是系统管理员
     */
    boolean existsByUserIdAndIsSystemAdminAndStatus(Long userId, Integer isSystemAdmin, Integer status);
}
