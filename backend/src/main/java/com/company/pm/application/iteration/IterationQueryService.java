package com.company.pm.application.iteration;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.iteration.model.Iteration;
import com.company.pm.domain.iteration.repository.IterationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 迭代查询应用服务
 */
@Service
@RequiredArgsConstructor
public class IterationQueryService {

    private final IterationRepository iterationRepository;

    public Page<Iteration> listIterations(int page, int size, String status, Integer year) {
        return iterationRepository.findIterations(page, size, status, year);
    }

    public Optional<Iteration> getIterationDetail(Long id) {
        return iterationRepository.findById(id);
    }
}
