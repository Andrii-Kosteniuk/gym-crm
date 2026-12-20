package com.epam.training.workload.service;

import com.epam.training.workload.domain.model.TrainerWorkload;
import com.epam.training.workload.dto.TrainerMonthlyWorkloadResponse;
import com.epam.training.workload.dto.TrainerWorkloadRequest;


public interface TrainerWorkloadService {

    void process(TrainerWorkloadRequest request);

    TrainerWorkload getYearMonthSummary(String username);

    TrainerMonthlyWorkloadResponse getMonthlySummary(String username, int year, int month);
}
