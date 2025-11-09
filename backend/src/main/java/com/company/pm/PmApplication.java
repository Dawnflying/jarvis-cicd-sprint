package com.company.pm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 研发项目管理工具 - 启动类
 * 
 * @author 开发团队
 */
@SpringBootApplication
@MapperScan("com.company.pm.infrastructure.persistence.mapper")
public class PmApplication {

    public static void main(String[] args) {
        SpringApplication.run(PmApplication.class, args);
    }
}

