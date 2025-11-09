package com.company.pm.domain.iteration.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.iteration.model.Iteration;

import java.util.Optional;

/**
 * 迭代仓储接口
 */
public interface IterationRepository {

    /**
     * 分页查询迭代列表
     *
     * @param page 当前页
     * @param size 每页数量
     * @param status 状态可选
     * @param year 年份可选
     * @return 分页结果
     */
    Page<Iteration> findIterations(int page, int size, String status, Integer year);

    /**
     * 根据ID查询迭代详情
     *
     * @param id 迭代ID
     * @return 迭代详情
     */
    Optional<Iteration> findById(Long id);

    /**
     * 保存迭代
     *
     * @param iteration 迭代对象
     * @return 保存后的迭代对象
     */
    Iteration save(Iteration iteration);
}
