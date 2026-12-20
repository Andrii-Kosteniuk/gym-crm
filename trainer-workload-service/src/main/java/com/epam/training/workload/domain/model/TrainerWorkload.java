package com.epam.training.workload.domain.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.Month;
import java.util.List;

@Getter @Setter
@EqualsAndHashCode
public class TrainerWorkload {

    private final String username;
    private final String firstName;
    private final String lastName;
    private final boolean trainerStatus;
    private final List<YearSummary> years;

    public TrainerWorkload(String username, String firstName, String lastName, boolean trainerStatus, List<YearSummary> years) {
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.trainerStatus = trainerStatus;
        this.years = List.copyOf(years);
    }

    public boolean getTrainerStatus() {
        return trainerStatus;
    }

    public record YearSummary(int year, List<MonthSummary> months) {
        public YearSummary {
            months = List.copyOf(months);
        }
    }

    public record MonthSummary(Month month, long trainingDuration) {
    }
}
