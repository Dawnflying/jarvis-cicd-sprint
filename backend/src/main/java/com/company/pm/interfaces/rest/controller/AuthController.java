package com.company.pm.interfaces.rest.controller;

import com.company.pm.application.auth.AuthApplicationService;
import com.company.pm.application.auth.dto.AuthResponseDto;
import com.company.pm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "用户认证相关接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthApplicationService authApplicationService;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户名密码登录")
    public Result<AuthResponseDto> login(@RequestBody LoginRequest request) {
        AuthResponseDto result = authApplicationService.login(request.getUsername(), request.getPassword());
        return Result.success(result);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册")
    public Result<AuthResponseDto> register(@RequestBody RegisterRequest request) {
        AuthResponseDto result = authApplicationService.register(
            request.getUsername(), 
            request.getPassword(), 
            request.getRealName(), 
            request.getEmail()
        );
        return Result.success(result);
    }

    @GetMapping("/current")
    @Operation(summary = "获取当前用户信息", description = "根据Token获取当前登录用户信息")
    public Result<AuthResponseDto.UserDto> getCurrentUser(@RequestHeader("Authorization") String authorization) {
        // 从Authorization头中提取Token
        String token = authorization.replace("Bearer ", "");
        AuthResponseDto.UserDto user = authApplicationService.getCurrentUser(token);
        return Result.success(user);
    }

    @Data
    static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        
        @NotBlank(message = "密码不能为空")
        private String password;
    }

    @Data
    static class RegisterRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        
        @NotBlank(message = "密码不能为空")
        private String password;
        
        @NotBlank(message = "真实姓名不能为空")
        private String realName;
        
        @Email(message = "邮箱格式不正确")
        private String email;
    }
}

