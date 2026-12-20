package com.epam.training.workload.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trainer_workload")
@Getter
@Setter
public class TrainerWorkloadEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trainer_username", nullable = false)
    private String trainerUsername;

    @Column(name = "trainer_first_name", nullable = false)
    private String trainerFirstName;

    @Column(name = "trainer_last_name", nullable = false)
    private String trainerLastName;

    @Column(nullable = false)
    private boolean trainerStatus;

    @OneToMany(
            mappedBy = "trainerWorkload",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<YearEntity> year = new ArrayList<>();
}
