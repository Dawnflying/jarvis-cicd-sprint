package com.company.pm.application.requirement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RequirementQueryService {

    private final RequirementRepository requirementRepository;

    public Page<Requirement> listRequirements(int page, int size, String status, String type, String priority, Long iterationId) {
        return requirementRepository.findRequirements(page, size, status, type, priority, iterationId);
    }

    public Optional<Requirement> requirementDetail(Long id) {
        return requirementRepository.findById(id);
    }
}
