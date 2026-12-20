
package com.epam.training.workload.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trainer_workload_year")
@Getter
@Setter
@NoArgsConstructor
public class YearEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "workload_year")
    private int year;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trainer_workload_id", nullable = false)
    private TrainerWorkloadEntity trainerWorkload;

    @OneToMany(
            mappedBy = "year",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MonthEntity> months = new ArrayList<>();

    public YearEntity(int year, TrainerWorkloadEntity trainerWorkload) {
        this.year = year;
        this.trainerWorkload = trainerWorkload;
    }
}
