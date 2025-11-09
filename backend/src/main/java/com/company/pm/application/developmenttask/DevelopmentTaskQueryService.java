package com.company.pm.application.developmenttask;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.developmenttask.model.DevelopmentTask;
import com.company.pm.domain.developmenttask.repository.DevelopmentTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 研发子任务查询服务
 */
@Service
@RequiredArgsConstructor
public class DevelopmentTaskQueryService {

    private final DevelopmentTaskRepository taskRepository;

    public Page<DevelopmentTask> listTasks(int page, int size, Long requirementId, Long architectId, Long assigneeId, String status) {
        return taskRepository.findTasks(page, size, requirementId, architectId, assigneeId, status);
    }

    public Optional<DevelopmentTask> taskDetail(Long id) {
        return taskRepository.findById(id);
    }
}

