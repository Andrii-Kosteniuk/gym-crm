package com.epam.training.workload.service;


import com.epam.training.workload.domain.model.TrainerWorkload;
import com.epam.training.workload.dto.TrainerMonthlyWorkloadResponse;
import com.epam.training.workload.dto.TrainerWorkloadRequest;
import com.epam.training.workload.exception.TrainerWorkloadNotFoundException;
import com.epam.training.workload.exception.TrainingNotFoundException;
import com.epam.training.workload.mapper.TrainerWorkloadMapper;
import com.epam.training.workload.persistence.*;
import com.epam.training.workload.repository.ProcessedTrainingRepository;
import com.epam.training.workload.repository.TrainerWorkloadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Month;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TrainerWorkloadServiceImpl implements TrainerWorkloadService {

    private final TrainerWorkloadRepository trainerRepository;
    private final ProcessedTrainingRepository processedTrainingRepository;
    private final TrainerWorkloadMapper mapper;

    @Override
    @Transactional
    public void process(TrainerWorkloadRequest request) {

        validateRequest(request);

        log.info(
                "Processing workload: trainingId={}, action={}, trainer={}, date={}, durationMinutes={}",
                request.trainingId(),
                request.action(),
                request.trainerUsername(),
                request.trainingDate(),
                request.trainingDuration()
        );

        switch (request.action()) {
            case ADD -> addTraining(request);
            case DELETE -> deleteTraining(request);
        }

    }

    private void addTraining(TrainerWorkloadRequest request) {

        if (isAlreadyProcessed(request)) {
            log.info("Training already processed: id={}", request.trainingId());
            return;
        }

        TrainerWorkloadEntity trainer = trainerRepository.findByTrainerUsername(request.trainerUsername()).orElseGet(() -> createTrainerWorkload(request));

        updateTrainerInformation(trainer, request);

        addYearMonthWorkload(trainer, request.trainingDate(), request.trainingDuration());

        trainerRepository.save(trainer);

        processedTrainingRepository.save(new ProcessedTrainingEntity(request.trainingId(), request.trainerUsername(), request.trainingDate(), request.trainingDuration()));

        log.info("Training workload added: trainingId={}", request.trainingId());
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerWorkload getYearMonthSummary(String username) {

        return trainerRepository.findByTrainerUsername(username).map(mapper::toTrainerWorkload).orElseThrow(() -> new TrainerWorkloadNotFoundException("Workload not found for username: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerMonthlyWorkloadResponse getMonthlySummary(String username, int year, int month) {

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        TrainerWorkload workload = getYearMonthSummary(username);

        long duration = workload.getYears().stream().filter(yearSummary -> yearSummary.year() == year).flatMap(yearSummary -> yearSummary.months().stream()).filter(monthSummary -> monthSummary.month().getValue() == month).mapToLong(TrainerWorkload.MonthSummary::trainingDuration).findFirst().orElse(0L);

        return new TrainerMonthlyWorkloadResponse(workload.getUsername(), workload.getFirstName(), workload.getLastName(), workload.getTrainerStatus(), year, month, duration);
    }


    private void deleteTraining(TrainerWorkloadRequest request) {

        ProcessedTrainingEntity training = processedTrainingRepository.findByTrainingId(request.trainingId())
                .orElseThrow(() -> new TrainingNotFoundException("Training not found: " + request.trainingId()));

        if (!training.getTrainerUsername().equals(request.trainerUsername())) {

            throw new IllegalArgumentException("Training does not belong to the specified trainer");
        }

        if (training.getStatus() == TrainingProcessingStatus.DELETED) {

            log.info("Training already deleted: id={}", training.getTrainingId());

            return;
        }


        TrainerWorkloadEntity trainer = trainerRepository.findByTrainerUsername(training.getTrainerUsername())
                .orElseThrow(() -> new TrainerWorkloadNotFoundException("Trainer workload not found"));

        YearEntity year = getYearEntity(trainer, training.getTrainingDate().getYear());

        MonthEntity month = getMonthEntity(year, training.getTrainingDate().getMonth());

        subtractMonthWorkload(training.getDurationMinutes(), month);

        training.markDeleted();

        log.info("Training workload deleted: trainingId={}", training.getTrainingId());
    }

    private static void subtractMonthWorkload(long durationMinutes, MonthEntity month) {
        long newDuration = month.getDurationMinutes() - durationMinutes;

        if (newDuration < 0) {
            throw new IllegalArgumentException("Training duration cannot become negative");
        }

        month.setDurationMinutes(newDuration);
    }

    private boolean isAlreadyProcessed(TrainerWorkloadRequest request) {

        return processedTrainingRepository.findByTrainingId(request.trainingId()).map(training -> {

            boolean sameTraining = training.getTrainerUsername().equals(request.trainerUsername()) && training.getTrainingDate().equals(request.trainingDate()) && training.getDurationMinutes() == request.trainingDuration();

            if (!sameTraining) {
                throw new IllegalArgumentException("Training ID already exists with different data");
            }

            return true;
        }).orElse(false);
    }

    private static MonthEntity getMonthEntity(YearEntity year, Month monthValue) {
        return year.getMonths().stream().filter(monthEntity -> monthEntity.getMonth() == monthValue).findFirst().orElseThrow(() -> new TrainerWorkloadNotFoundException("Month workload not found"));
    }

    private static YearEntity getYearEntity(TrainerWorkloadEntity trainer, int yearValue) {
        return trainer.getYear().stream().filter(yearEntity -> yearEntity.getYear() == yearValue).findFirst().orElseThrow(() -> new TrainerWorkloadNotFoundException("Year workload not found"));
    }


    private void addYearMonthWorkload(TrainerWorkloadEntity trainer, LocalDate trainingDate, long durationMinutes) {

        int yearValue = trainingDate.getYear();
        int month = trainingDate.getMonthValue();

        YearEntity year = createYearEntity(trainer, yearValue);

        MonthEntity monthEntity = createMonthEntity(year, month);

        monthEntity.setDurationMinutes(monthEntity.getDurationMinutes() + durationMinutes);
    }

    private static MonthEntity createMonthEntity(YearEntity year, int month) {
        return year.getMonths().stream().filter(m -> m.getMonth().getValue() == month).findFirst().orElseGet(() -> {
            MonthEntity newMonth = new MonthEntity(Month.of(month), year, 0L);
            year.getMonths().add(newMonth);

            return newMonth;
        });
    }

    private static YearEntity createYearEntity(TrainerWorkloadEntity trainer, int yearValue) {
        return trainer.getYear().stream().filter(y -> y.getYear() == yearValue).findFirst().orElseGet(() -> {
            YearEntity newYear = new YearEntity(yearValue, trainer);
            trainer.getYear().add(newYear);

            return newYear;
        });
    }

    private void validateRequest(TrainerWorkloadRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        if (request.trainingId() == null || request.trainingId() <= 0) {
            throw new IllegalArgumentException("Training ID must be positive");
        }

        if (request.trainerUsername() == null || request.trainerUsername().isBlank()) {
            throw new IllegalArgumentException("Trainer username cannot be blank");
        }

        if (request.trainingDate() == null) {
            throw new IllegalArgumentException("Training date cannot be null");
        }

        if (request.trainingDuration() <= 0) {
            throw new IllegalArgumentException("Training duration must be positive");
        }

        if (request.action() == null) {
            throw new IllegalArgumentException("Action cannot be null");
        }
    }


    private TrainerWorkloadEntity createTrainerWorkload(TrainerWorkloadRequest request) {
        TrainerWorkloadEntity entity = new TrainerWorkloadEntity();

        entity.setTrainerUsername(request.trainerUsername());
        entity.setTrainerFirstName(request.trainerFirstName());
        entity.setTrainerLastName(request.trainerLastName());
        entity.setTrainerStatus(request.active());

        return entity;
    }

    private void updateTrainerInformation(TrainerWorkloadEntity trainer, TrainerWorkloadRequest request) {
        trainer.setTrainerFirstName(request.trainerFirstName());
        trainer.setTrainerLastName(request.trainerLastName());
        trainer.setTrainerStatus(request.active());
    }
}
