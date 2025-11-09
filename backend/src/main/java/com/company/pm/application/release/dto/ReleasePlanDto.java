package com.company.pm.application.release.dto;

import com.company.pm.domain.release.model.ReleasePlan;
import lombok.Data;

/**
 * 发布计划DTO
 */
@Data
public class ReleasePlanDto {
    private Long id;
    private String releaseName;
    private String releaseType;
    private String plannedDate;
    private String actualDate;
    private String status;
    private ReleaseManagerDto releaseManager;
    private Integer itemsCount;

    @Data
    public static class ReleaseManagerDto {
        private Long id;
        private String realName;
    }

    public static ReleasePlanDto from(ReleasePlan releasePlan) {
        ReleasePlanDto dto = new ReleasePlanDto();
        dto.setId(releasePlan.getId());
        dto.setReleaseName(releasePlan.getReleaseName());
        dto.setReleaseType(releasePlan.getReleaseType());
        dto.setPlannedDate(releasePlan.getPlannedDate() != null ? releasePlan.getPlannedDate().toString() : null);
        dto.setActualDate(releasePlan.getActualDate() != null ? releasePlan.getActualDate().toString() : null);
        dto.setStatus(releasePlan.getStatus());
        dto.setItemsCount(releasePlan.getItems() != null ? releasePlan.getItems().size() : 0);
        
        // 如果有发布经理ID，需要查询用户信息（这里暂时不处理，需要时再添加）
        if (releasePlan.getReleaseManagerId() != null) {
            ReleaseManagerDto manager = new ReleaseManagerDto();
            manager.setId(releasePlan.getReleaseManagerId());
            dto.setReleaseManager(manager);
        }
        
        return dto;
    }
}

