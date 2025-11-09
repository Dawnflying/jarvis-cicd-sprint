package com.company.pm.application.requirement;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 需求自动状态流转服务
 * 根据业务事件自动更新需求状态
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RequirementAutoTransitionService {

    private final RequirementRepository requirementRepository;

    /**
     * 评审通过后自动流转状态
     * 
     * @param requirementId 需求ID
     * @param reviewDecision 评审决策：approved/rejected
     */
    @Transactional
    public void onReviewCompleted(Long requirementId, String reviewDecision) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));

        if (!Boolean.TRUE.equals(requirement.getAutoTransitionEnabled())) {
            log.info("需求 {} 未启用自动状态流转，跳过自动流转", requirementId);
            return;
        }

        if ("approved".equals(reviewDecision)) {
            handleReviewApproved(requirement);
        } else if ("rejected".equals(reviewDecision)) {
            handleReviewRejected(requirement);
        }

        requirementRepository.save(requirement);
        log.info("需求 {} 评审完成，状态自动流转至 {}", requirementId, requirement.getStatus());
    }

    /**
     * 处理评审通过
     */
    private void handleReviewApproved(Requirement requirement) {
        String currentStatus = requirement.getStatus();

        if ("quick_review".equals(currentStatus)) {
            // 快速通道：评审通过后直接进入开发
            requirement.updateStatus("developing", null, null, "快速评审通过，自动进入开发");
        } else if ("reviewing".equals(currentStatus)) {
            // 标准通道：评审通过后进入设计阶段
            requirement.updateStatus("approved", null, null, "需求评审通过，自动进入设计阶段");
        } else if ("design_reviewing".equals(currentStatus)) {
            // 设计评审通过
            requirement.updateStatus("design_approved", null, null, "设计评审通过，自动进入开发阶段");
        } else if ("test_analysis_reviewing".equals(currentStatus)) {
            // 测试分析评审通过（如果还有这个状态）
            requirement.updateStatus("testing", "test_analyzing", null, "测试分析评审通过，自动进入测试执行");
        }
    }

    /**
     * 处理评审驳回
     */
    private void handleReviewRejected(Requirement requirement) {
        String currentStatus = requirement.getStatus();
        
        if ("quick_review".equals(currentStatus) || "reviewing".equals(currentStatus)) {
            requirement.updateStatus("rejected", null, null, "评审驳回，返回草稿状态");
        } else if ("design_reviewing".equals(currentStatus)) {
            requirement.updateStatus("designing", requirement.getSubStatus(), null, "设计评审驳回，返回设计阶段");
        }
    }

    /**
     * MR合并后自动流转状态
     * 
     * @param requirementId 需求ID
     */
    @Transactional
    public void onMergeRequestMerged(Long requirementId) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));

        if (!Boolean.TRUE.equals(requirement.getAutoTransitionEnabled())) {
            log.info("需求 {} 未启用自动状态流转，跳过自动流转", requirementId);
            return;
        }

        String currentStatus = requirement.getStatus();
        if ("developing".equals(currentStatus)) {
            // 开发完成，进入测试阶段
            String workflowType = requirement.getWorkflowType() != null ? requirement.getWorkflowType() : "standard_track";
            if ("fast_track".equals(workflowType)) {
                // 快速通道：直接进入测试
                requirement.updateStatus("testing", null, null, "代码合并完成，自动进入测试阶段");
            } else {
                // 标准通道：进入测试分析（如果还在developing状态，可能需要先进入测试分析）
                requirement.updateStatus("testing", "test_analyzing", null, "代码合并完成，自动进入测试阶段");
            }
            requirementRepository.save(requirement);
            log.info("需求 {} MR合并完成，状态自动流转至 {}", requirementId, requirement.getStatus());
        }
    }

    /**
     * 测试通过后自动流转状态
     * 
     * @param requirementId 需求ID
     */
    @Transactional
    public void onTestPassed(Long requirementId) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));

        if (!Boolean.TRUE.equals(requirement.getAutoTransitionEnabled())) {
            log.info("需求 {} 未启用自动状态流转，跳过自动流转", requirementId);
            return;
        }

        String currentStatus = requirement.getStatus();
        if ("testing".equals(currentStatus)) {
            requirement.updateStatus("pending_release", null, null, "测试通过，自动进入待发布状态");
            requirementRepository.save(requirement);
            log.info("需求 {} 测试通过，状态自动流转至 {}", requirementId, requirement.getStatus());
        }
    }

    /**
     * 发布成功后自动流转状态
     * 
     * @param requirementId 需求ID
     */
    @Transactional
    public void onReleaseCompleted(Long requirementId) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));

        if (!Boolean.TRUE.equals(requirement.getAutoTransitionEnabled())) {
            log.info("需求 {} 未启用自动状态流转，跳过自动流转", requirementId);
            return;
        }

        String currentStatus = requirement.getStatus();
        if ("pending_release".equals(currentStatus)) {
            requirement.updateStatus("released", null, null, "发布成功，自动进入已发布状态");
            requirementRepository.save(requirement);
            log.info("需求 {} 发布成功，状态自动流转至 {}", requirementId, requirement.getStatus());
        }
    }

    /**
     * 测试发现缺陷，回退到开发状态
     * 
     * @param requirementId 需求ID
     */
    @Transactional
    public void onTestFailed(Long requirementId) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));

        if (!Boolean.TRUE.equals(requirement.getAutoTransitionEnabled())) {
            log.info("需求 {} 未启用自动状态流转，跳过自动流转", requirementId);
            return;
        }

        String currentStatus = requirement.getStatus();
        if ("testing".equals(currentStatus)) {
            requirement.updateStatus("developing", null, null, "测试发现缺陷，自动回退至开发状态");
            requirementRepository.save(requirement);
            log.info("需求 {} 测试失败，状态自动回退至 {}", requirementId, requirement.getStatus());
        }
    }
}

