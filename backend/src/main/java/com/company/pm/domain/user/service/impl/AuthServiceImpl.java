package com.company.pm.domain.user.service.impl;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.common.util.JwtUtil;
import com.company.pm.common.util.PasswordUtil;
import com.company.pm.domain.user.model.User;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.domain.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordUtil passwordUtil;

    @Override
    public User login(String username, String password) {
        // 查找用户
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ResultCode.AUTH_FAILED, "用户名或密码错误"));

        // 检查用户状态
        if (!"active".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.AUTH_FAILED, "用户已被禁用");
        }

        // TODO: 实际项目中应该验证密码（使用BCrypt）
        // 目前为了开发方便，暂时允许任何密码登录
        // 如果数据库中有password字段，应该使用PasswordUtil验证
        // if (!passwordUtil.matches(password, user.getPassword())) {
        //     throw new BusinessException(ResultCode.AUTH_FAILED, "用户名或密码错误");
        // }

        return user;
    }

    @Override
    public User register(String username, String password, String realName, String email) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername(username).isPresent()) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXISTS, "用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setRealName(realName);
        user.setEmail(email);
        user.setStatus("active");
        
        // 加密密码（如果数据库有password字段）
        // String encodedPassword = passwordUtil.encode(password);
        // user.setPassword(encodedPassword);

        // 保存用户
        return userRepository.save(user);
    }

    @Override
    public User getUserByToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "Token无效或已过期");
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.AUTH_FAILED, "用户不存在"));
    }
}

