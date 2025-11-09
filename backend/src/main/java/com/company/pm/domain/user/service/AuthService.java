package com.company.pm.domain.user.service;

import com.company.pm.domain.user.model.User;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户信息
     */
    User login(String username, String password);
    
    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @param realName 真实姓名
     * @param email 邮箱
     * @return 用户信息
     */
    User register(String username, String password, String realName, String email);
    
    /**
     * 根据Token获取用户信息
     * @param token JWT Token
     * @return 用户信息
     */
    User getUserByToken(String token);
}

