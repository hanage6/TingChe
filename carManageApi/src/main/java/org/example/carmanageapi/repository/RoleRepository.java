package org.example.carmanageapi.repository;

import org.example.carmanageapi.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 角色 Repository
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * 根据角色编码查询
     */
    Optional<Role> findByRoleCode(String roleCode);
}
