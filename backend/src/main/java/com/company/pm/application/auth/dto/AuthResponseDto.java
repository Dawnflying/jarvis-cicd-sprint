package com.company.pm.application.auth.dto;

import com.company.pm.domain.user.model.Role;
import com.company.pm.domain.user.model.User;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证响应DTO
 */
@Data
public class AuthResponseDto {
    private String token;
    private UserDto user;

    public static AuthResponseDto of(String token, User user) {
        AuthResponseDto dto = new AuthResponseDto();
        dto.setToken(token);
        dto.setUser(UserDto.from(user));
        return dto;
    }

    @Data
    public static class UserDto {
        private Long id;
        private String username;
        private String realName;
        private String email;
        private String phone;
        private String feishuUserId;
        private String avatarUrl;
        private String department;
        private String status;
        private List<RoleDto> roles;

        public static UserDto from(User user) {
            UserDto dto = new UserDto();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setRealName(user.getRealName());
            dto.setEmail(user.getEmail());
            dto.setPhone(user.getPhone());
            dto.setFeishuUserId(user.getFeishuUserId());
            dto.setAvatarUrl(user.getAvatarUrl());
            dto.setDepartment(user.getDepartment());
            dto.setStatus(user.getStatus());
            dto.setRoles(user.getRoles().stream()
                    .map(RoleDto::from)
                    .collect(Collectors.toList()));
            return dto;
        }
    }

    @Data
    public static class RoleDto {
        private Long id;
        private String roleName;
        private String roleCode;
        private String description;
        private List<String> permissions;

        public static RoleDto from(Role role) {
            RoleDto dto = new RoleDto();
            dto.setId(role.getId());
            dto.setRoleName(role.getRoleName());
            dto.setRoleCode(role.getRoleCode());
            dto.setDescription(role.getDescription());
            dto.setPermissions(List.copyOf(role.getPermissions()));
            return dto;
        }
    }
}

