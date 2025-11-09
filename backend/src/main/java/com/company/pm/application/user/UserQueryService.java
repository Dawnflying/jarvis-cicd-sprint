package com.company.pm.application.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.user.model.User;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.infrastructure.persistence.entity.UserEntity;
import com.company.pm.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户查询服务
 */
@Service
@RequiredArgsConstructor
public class UserQueryService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;

    /**
     * 分页查询用户列表
     */
    public Page<User> listUsers(int page, int size, String keyword) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(UserEntity::getUsername, keyword)
                .or().like(UserEntity::getRealName, keyword)
                .or().like(UserEntity::getEmail, keyword));
        }
        wrapper.eq(UserEntity::getStatus, "active"); // 只查询激活状态的用户
        wrapper.orderByDesc(UserEntity::getCreatedAt);
        
        Page<UserEntity> entityPage = userMapper.selectPage(new Page<>(page, size), wrapper);
        
        // 批量转换为领域模型
        Page<User> domainPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        List<User> users = entityPage.getRecords().stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
        domainPage.setRecords(users);
        
        return domainPage;
    }

    /**
     * 实体转领域模型（简化版，不加载角色信息以提高性能）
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
        
        // 可选：如果需要角色信息，可以在这里加载
        // List<RoleEntity> roleEntities = roleMapper.findRolesByUserId(entity.getId());
        // Set<Role> roles = roleEntities.stream()
        //         .map(this::toRoleDomain)
        //         .collect(Collectors.toSet());
        // user.setRoles(roles);
        
        return user;
    }

    /**
     * 查询用户详情
     */
    public Optional<User> getUserDetail(Long id) {
        return userRepository.findById(id);
    }
}

