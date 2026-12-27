package com.epam.training.workload.dto;

public record TrainerMonthlyWorkloadResponse(

        String username,
        String firstName,
        String lastName,
        boolean trainerStatus,
        int year,
        int month,
        long trainingSummaryDuration

) {


}
