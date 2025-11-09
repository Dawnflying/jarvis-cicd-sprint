package com.company.pm.application.auth;

import com.company.pm.application.auth.dto.AuthResponseDto;
import com.company.pm.common.util.JwtUtil;
import com.company.pm.domain.user.model.User;
import com.company.pm.domain.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 认证应用服务
 */
@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录
     */
    public AuthResponseDto login(String username, String password) {
        User user = authService.login(username, password);
        
        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        return AuthResponseDto.of(token, user);
    }

    /**
     * 用户注册
     */
    public AuthResponseDto register(String username, String password, String realName, String email) {
        User user = authService.register(username, password, realName, email);
        
        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        return AuthResponseDto.of(token, user);
    }

    /**
     * 获取当前用户信息
     */
    public AuthResponseDto.UserDto getCurrentUser(String token) {
        User user = authService.getUserByToken(token);
        return AuthResponseDto.UserDto.from(user);
    }
}

