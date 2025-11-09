package com.company.pm.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 编号生成服务
 */
@Service
@RequiredArgsConstructor
public class NumberGeneratorService {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 生成迭代编号
     * 格式: ITER-YYYYMMDD-XXX (例如: ITER-20250109-001)
     */
    @Transactional
    public String generateIterationNumber() {
        String prefix = "ITER-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return generateNumber("iteration", prefix);
    }

    /**
     * 生成需求编号
     * 格式: REQ-YYYYMMDD-XXX (例如: REQ-20250109-001)
     */
    @Transactional
    public String generateRequirementNumber() {
        String prefix = "REQ-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return generateNumber("requirement", prefix);
    }

    /**
     * 生成评审编号
     * 格式: REVIEW-YYYYMMDD-XXX (例如: REVIEW-20250109-001)
     */
    @Transactional
    public String generateReviewNumber() {
        String prefix = "REVIEW-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return generateNumber("review", prefix);
    }

    /**
     * 生成发布编号
     * 格式: RELEASE-YYYYMMDD-XXX (例如: RELEASE-20250109-001)
     */
    @Transactional
    public String generateReleaseNumber() {
        String prefix = "RELEASE-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return generateNumber("release", prefix);
    }

    /**
     * 生成研发子任务编号
     * 格式: TASK-YYYYMMDD-XXX (例如: TASK-20250109-001)
     */
    @Transactional
    public String generateTaskNumber() {
        String prefix = "TASK-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return generateNumber("task", prefix);
    }

    /**
     * 生成工作任务编号
     * 格式: WORKTASK-YYYYMMDD-XXX (例如: WORKTASK-20250109-001)
     */
    @Transactional
    public String generateWorkTaskNumber() {
        String prefix = "WORKTASK-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return generateNumber("work_task", prefix);
    }

    /**
     * 生成子任务编号
     * 格式: SUBTASK-YYYYMMDD-XXX (例如: SUBTASK-20250109-001)
     */
    @Transactional
    public String generateSubtaskNumber() {
        String prefix = "SUBTASK-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return generateNumber("subtask", prefix);
    }

    /**
     * 生成编号的核心方法
     * 使用数据库序列表来保证唯一性和顺序性
     */
    private String generateNumber(String type, String prefix) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询或创建序列记录
        String selectSql = "SELECT sequence_value FROM number_sequences WHERE type = ? AND date_str = ? FOR UPDATE";
        Integer sequence = jdbcTemplate.query(selectSql, 
            (rs) -> {
                if (rs.next()) {
                    return rs.getInt("sequence_value");
                }
                return null;
            },
            type, dateStr);

        int nextSequence;
        if (sequence == null) {
            // 创建新的序列记录
            String insertSql = "INSERT INTO number_sequences (type, date_str, sequence_value) VALUES (?, ?, 1)";
            jdbcTemplate.update(insertSql, type, dateStr);
            nextSequence = 1;
        } else {
            // 更新序列值
            nextSequence = sequence + 1;
            String updateSql = "UPDATE number_sequences SET sequence_value = ? WHERE type = ? AND date_str = ?";
            jdbcTemplate.update(updateSql, nextSequence, type, dateStr);
        }

        // 格式化为3位数字，不足补0
        return prefix + String.format("%03d", nextSequence);
    }
}

