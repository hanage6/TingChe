package org.example.carmanageapi.dto;

/**
 * 权限验证请求DTO
 */
public class PermissionCheckRequest {
    /** 用户ID */
    private Long userId;
    /** 要验证的权限 */
    private String permission;
    /** 角色权限列表（可选） */
    private java.util.List<String> rolePermissions;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getPermission() { return permission; }
    public void setPermission(String permission) { this.permission = permission; }
    public java.util.List<String> getRolePermissions() { return rolePermissions; }
    public void setRolePermissions(java.util.List<String> rolePermissions) { this.rolePermissions = rolePermissions; }
}
