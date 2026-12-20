package com.epam.training.workload.dto;

import java.time.Month;

public record MonthSummaryDto(

        Month month,
        long trainingSummaryDuration
) {
}
