package com.epam.training.workload.dto;

import java.util.List;

public record TrainerWorkloadSummaryResponse(

        String username,
        String firstName,
        String lastName,
        boolean trainerStatus,
        List<YearSummaryDto> years

) {
}
