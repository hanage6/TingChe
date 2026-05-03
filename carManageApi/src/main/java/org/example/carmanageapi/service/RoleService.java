package org.example.carmanageapi.service;

import org.example.carmanageapi.entity.Role;
import java.util.List;
import java.util.Optional;

/**
 * 角色服务接口
 */
public interface RoleService {
    List<Role> findAll();
    Optional<Role> findById(Long id);
    Optional<Role> findByRoleCode(String roleCode);
    Role save(Role role);
    Role update(Long id, Role role);
    void deleteById(Long id);
}
