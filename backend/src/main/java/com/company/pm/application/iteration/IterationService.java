package com.company.pm.application.iteration;

import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.iteration.model.Iteration;
import com.company.pm.domain.iteration.repository.IterationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 迭代应用服务
 */
@Service
@RequiredArgsConstructor
public class IterationService {

    private final IterationRepository iterationRepository;
    private final NumberGeneratorService numberGeneratorService;

    /**
     * 创建迭代
     */
    public Iteration createIteration(String iterationName, 
                                     java.time.LocalDate startDate, java.time.LocalDate endDate,
                                     java.time.LocalDate week1ReleaseDate, java.time.LocalDate week2ReleaseDate,
                                     Long ownerId, String description, String goals) {
        Iteration iteration = new Iteration();
        iteration.setIterationNumber(numberGeneratorService.generateIterationNumber());
        iteration.setIterationName(iterationName);
        iteration.setStartDate(startDate);
        iteration.setEndDate(endDate);
        iteration.setWeek1ReleaseDate(week1ReleaseDate);
        iteration.setWeek2ReleaseDate(week2ReleaseDate);
        iteration.setStatus("planning");
        iteration.setOwnerId(ownerId);
        iteration.setDescription(description);
        iteration.setGoals(goals);
        iteration.setCreatedAt(LocalDateTime.now());
        iteration.setUpdatedAt(LocalDateTime.now());
        
        return iterationRepository.save(iteration);
    }
}

