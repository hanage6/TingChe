package org.example.carmanageapi.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户特殊权限配置实体
 * 用于覆盖角色权限，给特定用户设置独立权限
 */
@Entity
@Table(name = "sys_user_special_permission")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UserSpecialPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    /**
     * 特殊权限列表
     * JSON格式：["all"] 或 ["dashboard","users"]
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "special_permissions", columnDefinition = "json")
    private List<String> specialPermissions;

    /**
     * 被禁止的权限列表
     * 优先级最高，即使角色有权限也会被禁止
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "forbidden_permissions", columnDefinition = "json")
    private List<String> forbiddenPermissions;

    /**
     * 是否系统管理员
     * 1-是，系统管理员无视所有权限限制
     * 0-否
     */
    @Column(name = "is_system_admin")
    private Integer isSystemAdmin = 0;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public List<String> getSpecialPermissions() { return specialPermissions; }
    public void setSpecialPermissions(List<String> specialPermissions) { this.specialPermissions = specialPermissions; }
    public List<String> getForbiddenPermissions() { return forbiddenPermissions; }
    public void setForbiddenPermissions(List<String> forbiddenPermissions) { this.forbiddenPermissions = forbiddenPermissions; }
    public Integer getIsSystemAdmin() { return isSystemAdmin; }
    public void setIsSystemAdmin(Integer isSystemAdmin) { this.isSystemAdmin = isSystemAdmin; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
