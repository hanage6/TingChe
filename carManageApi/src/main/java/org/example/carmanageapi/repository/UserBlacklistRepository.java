package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.UserBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 用户黑名单Repository
 */
@Repository
public interface UserBlacklistRepository extends JpaRepository<UserBlacklist, Long> {

    /**
     * 查询用户是否在有效黑名单中
     * 条件：状态为1 且 (过期时间为空 或 过期时间晚于当前时间)
     */
    Optional<UserBlacklist> findByUserIdAndStatusAndExpiryTimeAfterOrUserIdAndStatusAndExpiryTimeIsNull(
            Long userId, Integer status1, LocalDateTime now,
            Long userId2, Integer status2
    );

    /**
     * 简化查询：检查用户是否在黑名单中（生效中）
     */
    Optional<UserBlacklist> findByUserIdAndStatus(Long userId, Integer status);
}
