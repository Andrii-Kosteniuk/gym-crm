
package com.epam.training.workload.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Month;

@Entity
@Table(name = "trainer_workload_month")
@Getter
@Setter
@NoArgsConstructor
public class MonthEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "workload_month")
    private Month month;

    @Column(nullable = false)
    private Long durationMinutes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "year_id", nullable = false)
    private YearEntity year;

    @Version
    private Long version;

    public MonthEntity(Month month, YearEntity year, Long durationMinutes) {
        this.month = month;
        this.year = year;
        this.durationMinutes = durationMinutes;
    }
}
