package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.entity.Role;
import org.example.carmanageapi.repository.RoleRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleRepository roleRepository;

    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @GetMapping
    public Result<List<Role>> getAllRoles() {
        return Result.success(roleRepository.findAll());
    }

    @GetMapping("/{id}")
    public Result<Role> getRoleById(@PathVariable Long id) {
        return roleRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("角色不存在"));
    }

    @PostMapping
    public Result<Role> createRole(@RequestBody Role role) {
        return Result.success(roleRepository.save(role));
    }

    @PutMapping("/{id}")
    public Result<Role> updateRole(@PathVariable Long id, @RequestBody Role role) {
        role.setRoleId(id);
        return Result.success(roleRepository.save(role));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleRepository.deleteById(id);
        return Result.success();
    }
}
