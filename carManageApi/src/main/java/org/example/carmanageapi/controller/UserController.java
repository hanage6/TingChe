package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.entity.Role;
import org.example.carmanageapi.entity.User;
import org.example.carmanageapi.repository.RoleRepository;
import org.example.carmanageapi.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final RoleRepository roleRepository;
    public UserController(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 获取用户列表
     */
    @GetMapping
    public Result<List<User>> list() {
        return Result.success(userService.findAll());
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return userService.findById(id)
                .map(Result::success)
                .orElse(Result.error("用户不存在"));
    }

    /**
     * 创建用户
     */
    @PostMapping
    public Result<User> create(@RequestBody User user) {
        if (userService.existsByUsername(user.getUsername())) {
            return Result.error("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 处理角色关联
        if (user.getRole() != null && user.getRole().getRoleId() != null) {
            Role role = roleRepository.findById(user.getRole().getRoleId()).orElse(null);
            user.setRole(role);
        }
        return Result.success(userService.save(user));
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @RequestBody User user) {
        User existing = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        // 不更新密码
        user.setPassword(existing.getPassword());
        user.setUserId(id);
        // 处理角色关联
        if (user.getRole() != null && user.getRole().getRoleId() != null) {
            Role role = roleRepository.findById(user.getRole().getRoleId()).orElse(null);
            user.setRole(role);
        } else {
            user.setRole(existing.getRole());
        }
        return Result.success(userService.save(user));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteById(id);
        return Result.success();
    }
}
