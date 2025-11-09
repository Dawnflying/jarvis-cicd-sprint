package com.company.pm.common.util;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.List;

/**
 * 分页数据DTO
 */
@Data
public class PaginatedData<T> {
    private List<T> items;
    private Pagination pagination;

    @Data
    public static class Pagination {
        private Integer page;
        private Integer size;
        private Long total;
        private Integer totalPages;
    }

    /**
     * 将MyBatis-Plus的Page对象转换为PaginatedData
     */
    public static <T> PaginatedData<T> from(Page<T> page) {
        PaginatedData<T> result = new PaginatedData<>();
        result.setItems(page.getRecords());
        
        Pagination pagination = new Pagination();
        pagination.setPage((int) page.getCurrent());
        pagination.setSize((int) page.getSize());
        pagination.setTotal(page.getTotal());
        pagination.setTotalPages((int) page.getPages());
        result.setPagination(pagination);
        
        return result;
    }
}

