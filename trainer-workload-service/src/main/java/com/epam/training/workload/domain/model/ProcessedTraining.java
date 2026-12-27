package com.epam.training.workload.domain.model;

import com.epam.training.workload.persistence.TrainingProcessingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedTraining {

    private Long trainingId;
    private String trainerUsername;
    private LocalDate trainingDate;
    private long durationMinutes;
    private TrainingProcessingStatus status;

    public void markDeleted() {
        this.status = TrainingProcessingStatus.DELETED;
    }
}
