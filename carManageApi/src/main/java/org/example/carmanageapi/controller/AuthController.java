package org.example.carmanageapi.controller;

import org.example.carmanageapi.common.JwtTokenProvider;
import org.example.carmanageapi.common.Result;
import org.example.carmanageapi.dto.LoginRequest;
import org.example.carmanageapi.dto.LoginResponse;
import org.example.carmanageapi.entity.User;
import org.example.carmanageapi.exception.BusinessException;
import org.example.carmanageapi.service.UserIdAuthService;
import org.example.carmanageapi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 认证控制器
 * 集成UserID鉴权系统
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private UserIdAuthService userIdAuthService;

    public AuthController(UserService userService, JwtTokenProvider jwtTokenProvider) {
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * 用户登录（集成UserID鉴权）
     * 1. 验证用户名密码
     * 2. 检查是否在黑名单
     * 3. 检查是否是系统管理员
     * 4. 计算最终权限列表
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        System.out.println("Login attempt for user: " + request.getUsername());

        // 1. 验证用户存在
        User user = userService.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        // 2. 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 3. 检查用户状态是否禁用
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        Long userId = user.getUserId();

        // 4. UserID鉴权：检查是否在黑名单
        if (userIdAuthService.isBlacklisted(userId)) {
            var blacklistInfo = userIdAuthService.getBlacklistInfo(userId);
            String reason = blacklistInfo != null ? blacklistInfo.getReason() : "该账号已被禁止登录";
            throw new BusinessException(reason);
        }

        // 5. 获取角色权限（根据角色判断，这里简化处理，实际应该从角色-权限表读取）
        String roleCode = user.getRole() != null ? user.getRole().getRoleCode() : "";
        List<String> rolePermissions = getRolePermissions(roleCode);

        // 6. 获取UserID特殊权限配置
        var specialPerm = userIdAuthService.getUserSpecialPermission(userId);
        boolean isSystemAdmin = userIdAuthService.isSystemAdmin(userId);

        // 7. 计算最终权限列表
        List<String> finalPermissions = userIdAuthService.getUserFinalPermissions(userId, rolePermissions);

        // 8. 生成token
        String token = jwtTokenProvider.generateToken(user.getUsername());

        // 9. 构建响应
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .username(user.getUsername())
                .userId(userId)
                .nickname(user.getRealName())
                .roleName(user.getRole() != null ? user.getRole().getRoleName() : "")
                .isSystemAdmin(isSystemAdmin)
                .permissions(finalPermissions)
                .specialPermissions(specialPerm != null ? specialPerm.getSpecialPermissions() : null)
                .forbiddenPermissions(specialPerm != null ? specialPerm.getForbiddenPermissions() : null)
                .isBlacklisted(false)
                .build();

        System.out.println("User " + userId + " logged in. SystemAdmin: " + isSystemAdmin +
                          ", Permissions: " + finalPermissions);

        return Result.success(response);
    }

    /**
     * 根据角色码获取角色权限列表
     * （实际项目应该从数据库读取）
     */
    private List<String> getRolePermissions(String roleCode) {
        return switch (roleCode) {
            case "SUPER_ADMIN" -> List.of("dashboard", "users", "cars", "maintenance",
                    "dispatch", "dispatch-apply", "maintenance-apply",
                    "roles", "profile", "settings");
            case "SYSTEM_ADMIN" -> List.of("dashboard", "users", "cars", "maintenance",
                    "dispatch", "dispatch-apply", "maintenance-apply",
                    "roles", "profile", "settings");
            case "CAR_ADMIN" -> List.of("dashboard", "cars", "maintenance", "profile");
            case "DISPATCHER" -> List.of("dashboard", "dispatch", "profile");
            case "USER" -> List.of("dashboard", "dispatch-apply", "maintenance-apply", "profile");
            default -> List.of("dashboard", "dispatch-apply", "maintenance-apply", "profile");
        };
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
