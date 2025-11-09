package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.user.UserQueryService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.PaginatedData;
import com.company.pm.domain.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {

    private final UserQueryService userQueryService;

    @GetMapping
    @Operation(summary = "用户列表", description = "分页查询用户列表")
    public Result<PaginatedData<User>> listUsers(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "100") int size,
        @RequestParam(required = false) String keyword
    ) {
        Page<User> users = userQueryService.listUsers(page, size, keyword);
        return Result.success(PaginatedData.from(users));
    }

    @GetMapping("/{id}")
    @Operation(summary = "用户详情", description = "根据ID查询用户详情")
    public Result<User> getUserDetail(@PathVariable Long id) {
        return userQueryService.getUserDetail(id)
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "用户不存在"));
    }
}

