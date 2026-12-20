package com.epam.training.workload.facade;

import com.epam.training.workload.domain.model.TrainerWorkload;
import com.epam.training.workload.dto.TrainerMonthlyWorkloadResponse;
import com.epam.training.workload.dto.TrainerWorkloadRequest;
import com.epam.training.workload.dto.TrainerWorkloadSummaryResponse;
import com.epam.training.workload.mapper.TrainerWorkloadMapper;
import com.epam.training.workload.service.TrainerWorkloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrainerWorkloadFacade {

    private final TrainerWorkloadService trainerWorkloadService;
    private final TrainerWorkloadMapper mapper;


    public void processWorkload(TrainerWorkloadRequest request) {
        trainerWorkloadService.process(request);
    }

    @PreAuthorize("#username == authentication.name")
    public TrainerWorkloadSummaryResponse getSummary(String username) {
        TrainerWorkload summary = trainerWorkloadService.getYearMonthSummary(username);
        return mapper.toSummaryDto(summary);
    }

    @PreAuthorize("#username == authentication.name")
    public TrainerMonthlyWorkloadResponse getMonthlySummary(String username, int year, int month) {
        return trainerWorkloadService.getMonthlySummary(username, year, month);
    }
}
