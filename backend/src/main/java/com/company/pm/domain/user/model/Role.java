package com.company.pm.domain.user.model;

import lombok.Data;
import java.util.HashSet;
import java.util.Set;

/**
 * 角色
 */
@Data
public class Role {
    
    /**
     * 角色ID
     */
    private Long id;
    
    /**
     * 角色名称
     */
    private String roleName;
    
    /**
     * 角色编码
     */
    private String roleCode;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 权限列表
     */
    private Set<String> permissions = new HashSet<>();
    
    /**
     * 检查是否有权限
     */
    public boolean hasPermission(String permission) {
        return permissions.contains(permission) || permissions.contains("*");
    }
}

