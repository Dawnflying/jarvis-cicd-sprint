package com.company.pm.application.release;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.release.model.ReleasePlan;
import com.company.pm.domain.release.repository.ReleasePlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发布计划应用服务
 */
@Service
@RequiredArgsConstructor
public class ReleasePlanService {

    private final ReleasePlanRepository releasePlanRepository;
    private final NumberGeneratorService numberGeneratorService;

    /**
     * 创建发布计划
     */
    public ReleasePlan createReleasePlan(Long iterationId, String releaseName,
                                        String releaseType, LocalDate plannedDate,
                                        LocalDateTime releaseWindowStart, LocalDateTime releaseWindowEnd,
                                        Long releaseManagerId, Long reviewId, String environment,
                                        String releaseNotes, String rollbackPlan, String riskAssessment,
                                        String version, String buildNumber) {
        ReleasePlan releasePlan = new ReleasePlan();
        releasePlan.setReleaseNumber(numberGeneratorService.generateReleaseNumber());
        releasePlan.setIterationId(iterationId);
        releasePlan.setReleaseName(releaseName);
        releasePlan.setReleaseType(releaseType);
        releasePlan.setPlannedDate(plannedDate);
        releasePlan.setReleaseWindowStart(releaseWindowStart);
        releasePlan.setReleaseWindowEnd(releaseWindowEnd);
        releasePlan.setStatus("planning");
        releasePlan.setReleaseManagerId(releaseManagerId);
        releasePlan.setReviewId(reviewId);
        releasePlan.setEnvironment(environment != null ? environment : "production");
        releasePlan.setReleaseNotes(releaseNotes);
        releasePlan.setRollbackPlan(rollbackPlan);
        releasePlan.setRiskAssessment(riskAssessment);
        releasePlan.setVersion(version);
        releasePlan.setBuildNumber(buildNumber);
        releasePlan.setCreatedAt(LocalDateTime.now());
        releasePlan.setUpdatedAt(LocalDateTime.now());
        
        return releasePlanRepository.save(releasePlan);
    }

    /**
     * 更新发布计划
     */
    public ReleasePlan updateReleasePlan(Long id, Long iterationId, String releaseName,
                                        String releaseType, LocalDate plannedDate,
                                        LocalDateTime releaseWindowStart, LocalDateTime releaseWindowEnd,
                                        Long releaseManagerId, Long reviewId, String environment,
                                        String releaseNotes, String rollbackPlan, String riskAssessment,
                                        String version, String buildNumber) {
        ReleasePlan releasePlan = releasePlanRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "发布计划不存在"));
        
        releasePlan.setIterationId(iterationId);
        releasePlan.setReleaseName(releaseName);
        releasePlan.setReleaseType(releaseType);
        releasePlan.setPlannedDate(plannedDate);
        releasePlan.setReleaseWindowStart(releaseWindowStart);
        releasePlan.setReleaseWindowEnd(releaseWindowEnd);
        releasePlan.setReleaseManagerId(releaseManagerId);
        releasePlan.setReviewId(reviewId);
        if (environment != null) {
            releasePlan.setEnvironment(environment);
        }
        releasePlan.setReleaseNotes(releaseNotes);
        releasePlan.setRollbackPlan(rollbackPlan);
        releasePlan.setRiskAssessment(riskAssessment);
        releasePlan.setVersion(version);
        releasePlan.setBuildNumber(buildNumber);
        releasePlan.setUpdatedAt(LocalDateTime.now());
        
        return releasePlanRepository.save(releasePlan);
    }
}

