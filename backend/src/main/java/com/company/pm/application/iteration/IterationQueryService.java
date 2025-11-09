package com.company.pm.application.iteration;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.iteration.model.Iteration;
import com.company.pm.domain.iteration.repository.IterationRepository;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 迭代查询应用服务
 */
@Service
@RequiredArgsConstructor
public class IterationQueryService {

    private final IterationRepository iterationRepository;
    private final RequirementRepository requirementRepository;

    public Page<Iteration> listIterations(int page, int size, String status, Integer year) {
        return iterationRepository.findIterations(page, size, status, year);
    }

    public Optional<IterationDetail> getIterationDetail(Long id) {
        return iterationRepository.findById(id).map(iteration -> {
            IterationDetail detail = new IterationDetail();
            detail.setId(iteration.getId());
            detail.setIterationNumber(iteration.getIterationNumber());
            detail.setIterationName(iteration.getIterationName());
            detail.setStartDate(iteration.getStartDate());
            detail.setEndDate(iteration.getEndDate());
            detail.setWeek1ReleaseDate(iteration.getWeek1ReleaseDate());
            detail.setWeek2ReleaseDate(iteration.getWeek2ReleaseDate());
            detail.setStatus(iteration.getStatus());
            detail.setOwnerId(iteration.getOwnerId());
            detail.setDescription(iteration.getDescription());
            detail.setGoals(iteration.getGoals());
            detail.setRequirementIds(iteration.getRequirementIds());
            detail.setCreatedAt(iteration.getCreatedAt());
            detail.setUpdatedAt(iteration.getUpdatedAt());

            // 加载需求的详细信息
            List<Requirement> requirements = new ArrayList<>();
            if (iteration.getRequirementIds() != null && !iteration.getRequirementIds().isEmpty()) {
                for (Long requirementId : iteration.getRequirementIds()) {
                    requirementRepository.findById(requirementId).ifPresent(requirements::add);
                }
            }
            detail.setRequirements(requirements);

            // 计算统计信息
            IterationStatistics statistics = new IterationStatistics();
            statistics.setTotalRequirements(requirements.size());
            statistics.setCompletedRequirements(
                (int) requirements.stream()
                    .filter(req -> "released".equals(req.getStatus()) || "closed".equals(req.getStatus()))
                    .count()
            );
            statistics.setProgress(
                requirements.isEmpty() ? 0.0 :
                    (double) statistics.getCompletedRequirements() / requirements.size()
            );
            detail.setStatistics(statistics);

            return detail;
        });
    }

    /**
     * 迭代详情DTO（包含需求列表和统计信息）
     */
    @lombok.Data
    @lombok.EqualsAndHashCode(callSuper = false)
    public static class IterationDetail extends Iteration {
        private List<Requirement> requirements;
        private IterationStatistics statistics;
    }

    /**
     * 迭代统计信息
     */
    @lombok.Data
    public static class IterationStatistics {
        private Integer totalRequirements;
        private Integer completedRequirements;
        private Double progress;
    }
}
