package org.example.carmanageapi.config;

import org.example.carmanageapi.entity.Role;
import org.example.carmanageapi.entity.User;
import org.example.carmanageapi.repository.RoleRepository;
import org.example.carmanageapi.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 初始化5个标准角色
        String[][] roles = {
            {"SUPER_ADMIN", "超级管理员", "拥有系统所有权限"},
            {"ADMIN", "管理员", "拥有大部分管理权限"},
            {"CAR_ADMIN", "车辆管理员", "负责车辆信息管理"},
            {"DISPATCHER", "调度员", "负责车辆调度管理"},
            {"USER", "普通用户", "普通访问权限"}
        };

        for (String[] roleInfo : roles) {
            String code = roleInfo[0];
            String name = roleInfo[1];
            String desc = roleInfo[2];

            roleRepository.findByRoleCode(code).orElseGet(() -> {
                Role role = new Role();
                role.setRoleCode(code);
                role.setRoleName(name);
                role.setDescription(desc);
                role.setStatus(1);
                System.out.println("创建角色: " + name);
                return roleRepository.save(role);
            });
        }

        // 创建默认管理员用户
        Role superAdminRole = roleRepository.findByRoleCode("SUPER_ADMIN").orElse(null);
        if (!userRepository.existsByUsername("admin") && superAdminRole != null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRealName("超级管理员");
            admin.setStatus(1);
            admin.setRole(superAdminRole);
            userRepository.save(admin);
            System.out.println("默认管理员用户已创建: admin / 123456");
        }
    }
}
