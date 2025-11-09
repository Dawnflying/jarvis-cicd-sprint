package com.company.pm.domain.user.repository;

import com.company.pm.domain.user.model.User;

import java.util.Optional;

/**
 * 用户仓储接口
 */
public interface UserRepository {
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据ID查找用户
     */
    Optional<User> findById(Long id);
    
    /**
     * 保存用户
     */
    User save(User user);
}

