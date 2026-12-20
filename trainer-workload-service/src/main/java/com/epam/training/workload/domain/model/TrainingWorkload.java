package com.epam.training.workload.domain.model;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TrainingWorkload {

    private Long id;

    private String trainerUsername;

    private String trainerFirstName;

    private String trainerLastName;

    private String trainingName;

    private LocalDate trainingDate;

    private Long durationMinutes;
}
