package com.company.pm.domain.user.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户聚合根
 */
@Data
public class User {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 飞书用户ID
     */
    private String feishuUserId;
    
    /**
     * 头像URL
     */
    private String avatarUrl;
    
    /**
     * 部门
     */
    private String department;
    
    /**
     * 状态：active-激活, disabled-禁用
     */
    private String status;
    
    /**
     * 角色列表
     */
    private Set<Role> roles = new HashSet<>();
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 启用用户
     */
    public void enable() {
        this.status = "active";
    }
    
    /**
     * 禁用用户
     */
    public void disable() {
        this.status = "disabled";
    }
    
    /**
     * 添加角色
     */
    public void addRole(Role role) {
        this.roles.add(role);
    }
    
    /**
     * 移除角色
     */
    public void removeRole(Role role) {
        this.roles.remove(role);
    }
    
    /**
     * 检查是否有权限
     */
    public boolean hasPermission(String permission) {
        return roles.stream()
                .anyMatch(role -> role.hasPermission(permission));
    }
}

