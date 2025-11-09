package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.pm.domain.user.model.Role;
import com.company.pm.domain.user.model.User;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.infrastructure.persistence.entity.RoleEntity;
import com.company.pm.infrastructure.persistence.entity.UserEntity;
import com.company.pm.infrastructure.persistence.mapper.RoleMapper;
import com.company.pm.infrastructure.persistence.mapper.UserMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * MyBatis用户仓储实现
 */
@Repository
@RequiredArgsConstructor
public class MybatisUserRepository implements UserRepository {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Optional<User> findByUsername(String username) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getUsername, username);
        UserEntity entity = userMapper.selectOne(wrapper);
        return entity != null ? Optional.of(toDomain(entity)) : Optional.empty();
    }

    @Override
    public Optional<User> findById(Long id) {
        UserEntity entity = userMapper.selectById(id);
        return entity != null ? Optional.of(toDomain(entity)) : Optional.empty();
    }

    @Override
    public User save(User user) {
        UserEntity entity = toEntity(user);
        if (user.getId() == null) {
            userMapper.insert(entity);
            user.setId(entity.getId());
        } else {
            userMapper.updateById(entity);
        }
        return user;
    }

    /**
     * 实体转领域模型
     */
    private User toDomain(UserEntity entity) {
        User user = new User();
        user.setId(entity.getId());
        user.setUsername(entity.getUsername());
        user.setRealName(entity.getRealName());
        user.setEmail(entity.getEmail());
        user.setPhone(entity.getPhone());
        user.setFeishuUserId(entity.getFeishuUserId());
        user.setAvatarUrl(entity.getAvatarUrl());
        user.setDepartment(entity.getDepartment());
        user.setStatus(entity.getStatus());
        
        // 加载用户角色
        List<RoleEntity> roleEntities = roleMapper.findRolesByUserId(entity.getId());
        Set<Role> roles = roleEntities.stream()
                .map(this::toRoleDomain)
                .collect(Collectors.toSet());
        user.setRoles(roles);
        
        return user;
    }

    /**
     * 角色实体转领域模型
     */
    private Role toRoleDomain(RoleEntity entity) {
        Role role = new Role();
        role.setId(entity.getId());
        role.setRoleName(entity.getRoleName());
        role.setRoleCode(entity.getRoleCode());
        role.setDescription(entity.getDescription());
        
        // 解析权限JSON
        try {
            if (entity.getPermissions() != null && !entity.getPermissions().isEmpty()) {
                Set<String> permissions = objectMapper.readValue(
                    entity.getPermissions(), 
                    new TypeReference<Set<String>>() {}
                );
                role.setPermissions(permissions);
            }
        } catch (Exception e) {
            // 解析失败，使用空集合
            role.setPermissions(Set.of());
        }
        
        return role;
    }

    /**
     * 领域模型转实体
     */
    private UserEntity toEntity(User user) {
        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setRealName(user.getRealName());
        entity.setEmail(user.getEmail());
        entity.setPhone(user.getPhone());
        entity.setFeishuUserId(user.getFeishuUserId());
        entity.setAvatarUrl(user.getAvatarUrl());
        entity.setDepartment(user.getDepartment());
        entity.setStatus(user.getStatus());
        return entity;
    }
}

