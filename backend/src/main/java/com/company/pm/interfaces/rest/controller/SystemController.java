package com.company.pm.interfaces.rest.controller;

import com.company.pm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查控制器
 */
@Tag(name = "系统管理", description = "系统管理相关接口")
@RestController
@RequestMapping("/system")
public class SystemController {
    
    @Operation(summary = "健康检查", description = "检查系统是否正常运行")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("系统运行正常");
    }
}

