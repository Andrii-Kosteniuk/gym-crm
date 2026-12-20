package com.epam.training.workload.mapper;

import com.epam.training.workload.domain.model.TrainerWorkload;
import com.epam.training.workload.dto.MonthSummaryDto;
import com.epam.training.workload.dto.TrainerWorkloadRequest;
import com.epam.training.workload.dto.TrainerWorkloadSummaryResponse;
import com.epam.training.workload.persistence.MonthEntity;
import com.epam.training.workload.persistence.TrainerWorkloadEntity;
import com.epam.training.workload.persistence.YearEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TrainerWorkloadMapper {

    @Mapping(target = "username", source = "trainerUsername")
    @Mapping(target = "firstName", source = "trainerFirstName")
    @Mapping(target = "lastName", source = "trainerLastName")
    @Mapping(target = "years", source = "year")
    TrainerWorkload toTrainerWorkload(TrainerWorkloadEntity entity);

    @Mapping(target = "year", source = "year")
    @Mapping(target = "months", source = "months")
    TrainerWorkload.YearSummary toYearSummary(YearEntity entity);

    @Mapping(target = "month", source = "month")
    @Mapping(target = "trainingDuration", source = "durationMinutes")
    TrainerWorkload.MonthSummary toMonthSummary(MonthEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "year", ignore = true)
    @Mapping(target = "trainerStatus", source = "active")
    TrainerWorkloadEntity toTrainerEntity(TrainerWorkloadRequest request);

    @Mapping(target = "years", source = "years")
    TrainerWorkloadSummaryResponse toSummaryDto(TrainerWorkload workload);

    @Mapping(target = "trainingSummaryDuration", source = "trainingDuration")
    MonthSummaryDto toMonthSummaryDto(TrainerWorkload.MonthSummary monthSummary);
}
