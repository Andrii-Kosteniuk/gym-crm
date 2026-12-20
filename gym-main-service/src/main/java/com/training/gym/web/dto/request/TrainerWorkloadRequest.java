package com.training.gym.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record TrainerWorkloadRequest(

        @NotNull
        Long trainingId,

        @NotBlank
        String trainerUsername,

        @NotBlank
        String trainerFirstName,

        @NotBlank
        String trainerLastName,

        boolean active,

        @NotNull
        LocalDate trainingDate,

        @Positive
        long trainingDuration,

        @NotNull
        WorkloadAction action
) {

    public enum WorkloadAction {
        ADD,
        DELETE
    }
}
