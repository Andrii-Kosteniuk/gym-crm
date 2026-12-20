package com.epam.training.workload.persistence;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "processed_trainings")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessedTrainingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "training_id", nullable = false, updatable = false)
    private Long trainingId;

    @Column(name = "trainer_username", nullable = false, updatable = false)
    private String trainerUsername;

    @Column(name = "training_date", nullable = false, updatable = false)
    private LocalDate trainingDate;

    @Column(name = "duration_minutes", nullable = false, updatable = false)
    private long durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrainingProcessingStatus status;

    @Version
    private Long version;

    public ProcessedTrainingEntity(Long trainingId, String trainerUsername, LocalDate trainingDate, long durationMinutes) {
        this.trainingId = trainingId;
        this.trainerUsername = trainerUsername;
        this.trainingDate = trainingDate;
        this.durationMinutes = durationMinutes;
        this.status = TrainingProcessingStatus.ACTIVE;
    }

    public void markDeleted() {
        this.status = TrainingProcessingStatus.DELETED;
    }

}