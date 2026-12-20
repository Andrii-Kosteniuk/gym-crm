package com.epam.training.workload.dto;

import java.util.List;

public record YearSummaryDto(

        int year,
        List<MonthSummaryDto> months
) {
}
