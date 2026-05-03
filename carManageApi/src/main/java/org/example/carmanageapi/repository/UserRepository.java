package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户 Repository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查询
     */
    Optional<User> findByUsername(String username);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 根据角色 ID 查询用户列表
     */
    List<User> findByRoleRoleId(Long roleId);

    /**
     * 根据状态查询用户
     */
    List<User> findByStatus(Integer status);
}
