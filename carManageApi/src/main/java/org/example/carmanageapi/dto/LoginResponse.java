package org.example.carmanageapi.dto;

import java.util.List;

/**
 * 登录响应DTO
 * 包含用户基本信息、token、权限配置
 */
public class LoginResponse {
    private String token;
    private String username;
    private String roleName;
    private Long userId;
    private String nickname;

    // ====== UserID 鉴权相关字段 ======
    /** 是否系统管理员 */
    private Boolean isSystemAdmin;
    /** 最终权限列表 */
    private List<String> permissions;
    /** 特殊权限列表 */
    private List<String> specialPermissions;
    /** 被禁止的权限列表 */
    private List<String> forbiddenPermissions;
    /** 是否在黑名单中 */
    private Boolean isBlacklisted;
    /** 黑名单原因 */
    private String blacklistReason;

    public LoginResponse() {}

    private LoginResponse(Builder builder) {
        this.token = builder.token;
        this.username = builder.username;
        this.roleName = builder.roleName;
        this.userId = builder.userId;
        this.nickname = builder.nickname;
        this.isSystemAdmin = builder.isSystemAdmin;
        this.permissions = builder.permissions;
        this.specialPermissions = builder.specialPermissions;
        this.forbiddenPermissions = builder.forbiddenPermissions;
        this.isBlacklisted = builder.isBlacklisted;
        this.blacklistReason = builder.blacklistReason;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String token;
        private String username;
        private String roleName;
        private Long userId;
        private String nickname;
        private Boolean isSystemAdmin = false;
        private List<String> permissions;
        private List<String> specialPermissions;
        private List<String> forbiddenPermissions;
        private Boolean isBlacklisted = false;
        private String blacklistReason;

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder roleName(String roleName) {
            this.roleName = roleName;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder nickname(String nickname) {
            this.nickname = nickname;
            return this;
        }

        public Builder isSystemAdmin(Boolean isSystemAdmin) {
            this.isSystemAdmin = isSystemAdmin;
            return this;
        }

        public Builder permissions(List<String> permissions) {
            this.permissions = permissions;
            return this;
        }

        public Builder specialPermissions(List<String> specialPermissions) {
            this.specialPermissions = specialPermissions;
            return this;
        }

        public Builder forbiddenPermissions(List<String> forbiddenPermissions) {
            this.forbiddenPermissions = forbiddenPermissions;
            return this;
        }

        public Builder isBlacklisted(Boolean isBlacklisted) {
            this.isBlacklisted = isBlacklisted;
            return this;
        }

        public Builder blacklistReason(String blacklistReason) {
            this.blacklistReason = blacklistReason;
            return this;
        }

        public LoginResponse build() {
            return new LoginResponse(this);
        }
    }

    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public Boolean getIsSystemAdmin() { return isSystemAdmin; }
    public void setIsSystemAdmin(Boolean isSystemAdmin) { this.isSystemAdmin = isSystemAdmin; }
    public List<String> getPermissions() { return permissions; }
    public void setPermissions(List<String> permissions) { this.permissions = permissions; }
    public List<String> getSpecialPermissions() { return specialPermissions; }
    public void setSpecialPermissions(List<String> specialPermissions) { this.specialPermissions = specialPermissions; }
    public List<String> getForbiddenPermissions() { return forbiddenPermissions; }
    public void setForbiddenPermissions(List<String> forbiddenPermissions) { this.forbiddenPermissions = forbiddenPermissions; }
    public Boolean getIsBlacklisted() { return isBlacklisted; }
    public void setIsBlacklisted(Boolean isBlacklisted) { this.isBlacklisted = isBlacklisted; }
    public String getBlacklistReason() { return blacklistReason; }
    public void setBlacklistReason(String blacklistReason) { this.blacklistReason = blacklistReason; }
}
