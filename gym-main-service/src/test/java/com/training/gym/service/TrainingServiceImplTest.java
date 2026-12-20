package com.training.gym.service;

import com.training.gym.domain.model.*;
import com.training.gym.exception.BusinessRuleViolationException;
import com.training.gym.exception.UserNotFoundException;
import com.training.gym.exception.WorkloadServiceUnavailableException;
import com.training.gym.feign.TrainerWorkloadService;
import com.training.gym.persistence.entity.TraineeEntity;
import com.training.gym.persistence.entity.TrainerEntity;
import com.training.gym.persistence.entity.TrainingEntity;
import com.training.gym.persistence.entity.TrainingTypeEntity;
import com.training.gym.repository.TraineeRepository;
import com.training.gym.repository.TrainerRepository;
import com.training.gym.repository.TrainingRepository;
import com.training.gym.repository.TrainingTypeRepository;
import com.training.gym.service.mapper.TraineePersistenceMapper;
import com.training.gym.service.mapper.TrainerPersistenceMapper;
import com.training.gym.service.mapper.TrainingPersistenceMapper;
import com.training.gym.service.mapper.TrainingTypePersistenceMapper;
import com.training.gym.service.training.TrainingServiceImpl;
import com.training.gym.web.dto.request.TrainerWorkloadRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    private static final String TRAINEE_USERNAME = "james.bond";
    private static final String TRAINER_USERNAME = "sarah.connor";
    private static final Long TRAINEE_ID = 1L;
    private static final Long TRAINER_ID = 2L;
    private static final Long TRAINING_TYPE_ID = 3L;
    private static final Long TRAINING_ID = 10L;

    private static final LocalDate TRAINING_DATE =
            LocalDate.now().plusDays(2);

    private static final Duration TRAINING_DURATION =
            Duration.ofMinutes(45);

    @Mock
    TrainingRepository trainingRepository;

    @Mock
    TraineeRepository traineeRepository;

    @Mock
    TrainerRepository trainerRepository;

    @Mock
    TrainingTypeRepository trainingTypeRepository;

    @Mock
    TrainingPersistenceMapper trainingMapper;

    @Mock
    TraineePersistenceMapper traineeMapper;

    @Mock
    TrainerPersistenceMapper trainerMapper;

    @Mock
    TrainingTypePersistenceMapper trainingTypeMapper;

    @Mock
    TrainerWorkloadService workloadService;

    @InjectMocks
    TrainingServiceImpl service;

    @Test
    void shouldCreateTrainingAndNotifyWorkloadService() {
        var input = training();
        var trainee = trainee(true);
        var trainer = trainer(true, TRAINING_TYPE_ID);
        var trainingType = trainingType();
        var entity = new TrainingEntity();
        var savedEntity = savedTrainingEntity();
        var expected = Training.builder().id(TRAINING_ID).build();

        stubParticipants(trainee, trainer, trainingType);

        when(trainingMapper.toTrainingEntity(input))
                .thenReturn(entity);
        when(trainingRepository.save(entity))
                .thenReturn(savedEntity);
        when(trainingMapper.toTrainingDomain(savedEntity))
                .thenReturn(expected);

        var result = service.createTraining(input);

        assertSame(expected, result);
        assertSame(trainee, input.getTrainee());
        assertSame(trainer, input.getTrainer());
        assertSame(trainingType, input.getTrainingType());

        var order = inOrder(trainingRepository, workloadService);

        order.verify(trainingRepository).save(entity);
        order.verify(workloadService).sendRequest(workloadRequest());
        order.verifyNoMoreInteractions();
    }

    @Test
    void shouldRejectNullTraining() {

        assertThrows(
                NullPointerException.class,
                () -> service.createTraining(null)
        );

        verifyNoInteractions(
                traineeRepository,
                trainerRepository,
                trainingTypeRepository,
                trainingRepository,
                workloadService
        );
    }

    @Test
    void shouldRejectMissingTraineeReference() {
        var input = training();
        input.setTrainee(null);

        assertThrows(
                NullPointerException.class,
                () -> service.createTraining(input)
        );

        verifyNoInteractions(
                traineeRepository,
                trainingRepository,
                workloadService
        );
    }

    @Test
    void shouldRejectMissingTrainee() {
        var input = training();

        when(traineeRepository.findByUserName(TRAINEE_USERNAME))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> service.createTraining(input)
        );

        verifyNoInteractions(
                trainerRepository,
                trainingTypeRepository,
                trainingRepository,
                workloadService
        );
    }

    @Test
    void shouldRejectMissingTrainer() {
        var input = training();

        when(traineeRepository.findByUserName(TRAINEE_USERNAME))
                .thenReturn(Optional.of(new TraineeEntity()));

        when(trainerRepository.findByUserName(TRAINER_USERNAME))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> service.createTraining(input)
        );

        verifyNoInteractions(
                trainingTypeRepository,
                trainingRepository,
                workloadService
        );
    }

    @Test
    void shouldRejectMissingTrainingType() {
        var input = training();

        when(traineeRepository.findByUserName(TRAINEE_USERNAME))
                .thenReturn(Optional.of(new TraineeEntity()));

        when(trainerRepository.findByUserName(TRAINER_USERNAME))
                .thenReturn(Optional.of(new TrainerEntity()));

        when(trainingTypeRepository.findById(TRAINING_TYPE_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> service.createTraining(input)
        );

        verifyNoInteractions(
                trainingRepository,
                workloadService
        );
    }

    @Test
    void shouldRejectInactiveTrainee() {
        var input = training();

        stubParticipants(
                trainee(false),
                trainer(true, TRAINING_TYPE_ID),
                trainingType()
        );

        var exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> service.createTraining(input)
        );

        assertEquals(
                "Cannot create training for inactive trainee",
                exception.getMessage()
        );

        verifyNoInteractions(
                trainingRepository,
                trainingMapper,
                workloadService
        );
    }

    @Test
    void shouldRejectInactiveTrainer() {
        var input = training();

        stubParticipants(
                trainee(true),
                trainer(false, TRAINING_TYPE_ID),
                trainingType()
        );

        var exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> service.createTraining(input)
        );

        assertEquals(
                "Cannot create training with inactive trainer",
                exception.getMessage()
        );

        verifyNoInteractions(
                trainingRepository,
                trainingMapper,
                workloadService
        );
    }

    @Test
    void shouldRejectSpecializationMismatch() {
        var input = training();

        stubParticipants(
                trainee(true),
                trainer(true, 9L),
                trainingType()
        );

        var exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> service.createTraining(input)
        );

        assertEquals(
                "Training type does not match trainer specialization",
                exception.getMessage()
        );

        verifyNoInteractions(
                trainingRepository,
                trainingMapper,
                workloadService
        );
    }

    @Test
    void shouldNotNotifyWorkloadServiceWhenSavingFails() {
        var input = training();
        var entity = new TrainingEntity();

        stubParticipants(
                trainee(true),
                trainer(true, TRAINING_TYPE_ID),
                trainingType()
        );

        when(trainingMapper.toTrainingEntity(input))
                .thenReturn(entity);

        when(trainingRepository.save(entity))
                .thenThrow(new IllegalStateException("Database failure"));

        assertThrows(
                IllegalStateException.class,
                () -> service.createTraining(input)
        );

        verifyNoInteractions(workloadService);
        verify(trainingMapper, never()).toTrainingDomain(any());
    }

    @Test
    void shouldPropagateWorkloadServiceFailure() {
        var input = training();
        var entity = new TrainingEntity();
        var savedEntity = savedTrainingEntity();

        stubParticipants(
                trainee(true),
                trainer(true, TRAINING_TYPE_ID),
                trainingType()
        );

        when(trainingMapper.toTrainingEntity(input))
                .thenReturn(entity);

        when(trainingRepository.save(entity))
                .thenReturn(savedEntity);

        var failure = new WorkloadServiceUnavailableException(
                "Workload service unavailable",
                new IllegalStateException("Connection failed")
        );

        doThrow(failure)
                .when(workloadService)
                .sendRequest(workloadRequest());

        var exception = assertThrows(
                WorkloadServiceUnavailableException.class,
                () -> service.createTraining(input)
        );

        assertSame(failure, exception);

        verify(workloadService).sendRequest(workloadRequest());
        verify(trainingMapper, never()).toTrainingDomain(any());
    }

    @Test
    void shouldFindTrainingById() {
        var entity = new TrainingEntity();
        var expected = training();

        when(trainingRepository.findById(TRAINING_ID))
                .thenReturn(Optional.of(entity));

        when(trainingMapper.toTrainingDomain(entity))
                .thenReturn(expected);

        var result = service.getTrainingById(TRAINING_ID);

        assertSame(expected, result);
        verify(trainingRepository).findById(TRAINING_ID);
        verify(trainingMapper).toTrainingDomain(entity);
        verifyNoInteractions(workloadService);
    }

    @Test
    void shouldRejectMissingTraining() {
        when(trainingRepository.findById(99L))
                .thenReturn(Optional.empty());

        var exception = assertThrows(
                UserNotFoundException.class,
                () -> service.getTrainingById(99L)
        );

        assertEquals(
                "Training with id 99 not found",
                exception.getMessage()
        );

        verifyNoInteractions(trainingMapper, workloadService);
    }

    private Training training() {
        return Training.builder()
                .trainee(trainee(true))
                .trainer(trainer(true, TRAINING_TYPE_ID))
                .trainingType(trainingType())
                .trainingName("Session")
                .trainingDate(TRAINING_DATE)
                .trainingDuration(TRAINING_DURATION)
                .build();
    }

    private Trainee trainee(boolean active) {
        return Trainee.builder()
                .id(TRAINEE_ID)
                .user(User.builder()
                        .userName(TRAINEE_USERNAME)
                        .firstName("James")
                        .lastName("Bond")
                        .active(active)
                        .build())
                .build();
    }

    private Trainer trainer(boolean active, Long specializationId) {
        return Trainer.builder()
                .id(TRAINER_ID)
                .user(User.builder()
                        .userName(TRAINER_USERNAME)
                        .firstName("Sarah")
                        .lastName("Connor")
                        .active(active)
                        .build())
                .specialization(TrainingType.builder()
                        .id(specializationId)
                        .build())
                .build();
    }

    private TrainingType trainingType() {
        return TrainingType.builder()
                .id(TRAINING_TYPE_ID)
                .build();
    }

    private TrainingEntity savedTrainingEntity() {
        var entity = mock(TrainingEntity.class);

        when(entity.getId()).thenReturn(TRAINING_ID);
        when(entity.getTrainingDate()).thenReturn(TRAINING_DATE);
        when(entity.getTrainingDuration()).thenReturn(TRAINING_DURATION);

        return entity;
    }

    private TrainerWorkloadRequest workloadRequest() {
        return new TrainerWorkloadRequest(
                TRAINING_ID,
                TRAINER_USERNAME,
                "Sarah",
                "Connor",
                true,
                TRAINING_DATE,
                TRAINING_DURATION.toMinutes(),
                TrainerWorkloadRequest.WorkloadAction.ADD
        );
    }

    private void stubParticipants(
            Trainee trainee,
            Trainer trainer,
            TrainingType trainingType
    ) {
        var traineeEntity = new TraineeEntity();
        var trainerEntity = new TrainerEntity();
        var typeEntity = new TrainingTypeEntity();

        when(traineeRepository.findByUserName(TRAINEE_USERNAME))
                .thenReturn(Optional.of(traineeEntity));

        when(trainerRepository.findByUserName(TRAINER_USERNAME))
                .thenReturn(Optional.of(trainerEntity));

        when(trainingTypeRepository.findById(TRAINING_TYPE_ID))
                .thenReturn(Optional.of(typeEntity));

        when(traineeMapper.toTraineeDomain(traineeEntity))
                .thenReturn(trainee);

        when(trainerMapper.toTrainerDomain(trainerEntity))
                .thenReturn(trainer);

        when(trainingTypeMapper.toTrainingTypeDomain(typeEntity))
                .thenReturn(trainingType);
    }
}