package com.company.pm.application.release;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.release.dto.ReleasePlanDto;
import com.company.pm.domain.release.model.ReleasePlan;
import com.company.pm.domain.release.repository.ReleasePlanRepository;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.infrastructure.persistence.mapper.ReleaseItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 发布计划查询服务
 */
@Service
@RequiredArgsConstructor
public class ReleasePlanQueryService {

    private final ReleasePlanRepository releasePlanRepository;
    private final UserRepository userRepository;
    private final ReleaseItemMapper releaseItemMapper;

    /**
     * 分页查询发布计划列表
     */
    public Page<ReleasePlanDto> listReleasePlans(int page, int size, Long iterationId, String releaseType, String status) {
        Page<ReleasePlan> releasePlans = releasePlanRepository.findReleasePlans(page, size, iterationId, releaseType, status);
        
        // 转换为DTO并加载发布经理信息和发布项数量
        List<ReleasePlanDto> dtos = releasePlans.getRecords().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        
        Page<ReleasePlanDto> dtoPage = new Page<>(releasePlans.getCurrent(), releasePlans.getSize(), releasePlans.getTotal());
        dtoPage.setRecords(dtos);
        return dtoPage;
    }

    /**
     * 查询发布计划详情
     */
    public Optional<ReleasePlanDto> getReleasePlanDetail(Long id) {
        return releasePlanRepository.findById(id)
                .map(this::toDto);
    }

    /**
     * 转换为DTO
     */
    private ReleasePlanDto toDto(ReleasePlan releasePlan) {
        ReleasePlanDto dto = ReleasePlanDto.from(releasePlan);
        
        // 加载发布经理信息
        if (releasePlan.getReleaseManagerId() != null) {
            userRepository.findById(releasePlan.getReleaseManagerId())
                    .ifPresent(user -> {
                        ReleasePlanDto.ReleaseManagerDto manager = new ReleasePlanDto.ReleaseManagerDto();
                        manager.setId(user.getId());
                        manager.setRealName(user.getRealName());
                        dto.setReleaseManager(manager);
                    });
        }
        
        // 加载发布项数量
        Long itemsCount = releaseItemMapper.countByReleasePlanId(releasePlan.getId());
        dto.setItemsCount(itemsCount != null ? itemsCount.intValue() : 0);
        
        return dto;
    }
}

