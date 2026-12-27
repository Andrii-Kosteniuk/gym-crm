package com.epam.training.workload;

import com.epam.training.workload.dto.TrainerWorkloadRequest;
import com.epam.training.workload.dto.WorkloadAction;
import com.epam.training.workload.exception.TrainingNotFoundException;
import com.epam.training.workload.service.TrainerWorkloadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {"gym.messaging.listener-enabled=false", "eureka.client.enabled=false", "spring.cloud.discovery.enabled=false", "spring.h2.console.enabled=false", "gym.security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="})
class TrainerWorkloadServiceIntegrationTest {

    @Autowired
    private TrainerWorkloadService service;

    @Test
    void shouldAddTrainingToMonthlyWorkload() {
        TrainerWorkloadRequest request = request(101L, "trainer.one", 60L, WorkloadAction.ADD);

        service.process(request);

        var summary = service.getMonthlySummary("trainer.one", 2027, 1);

        assertEquals(60L, summary.trainingSummaryDuration());
    }

    @Test
    void shouldAccumulateTrainingsInSameMonth() {
        var first = request(102L, "trainer.two", 60L, WorkloadAction.ADD);
        var second = request(103L, "trainer.two", 45L, WorkloadAction.ADD);

        service.process(first);
        service.process(second);

        var summary = service.getMonthlySummary("trainer.two", 2027, 1);

        assertEquals(105L, summary.trainingSummaryDuration());
    }

    @Test
    void shouldNotAddSameTrainingTwice() {
        var request = request(104L, "trainer.three", 60L, WorkloadAction.ADD);

        service.process(request);
        service.process(request);

        var summary = service.getMonthlySummary("trainer.three", 2027, 1);

        assertEquals(60L, summary.trainingSummaryDuration());
    }

    @Test
    void shouldSubtractDeletedTraining() {
        var first = request(105L, "trainer.four", 60L, WorkloadAction.ADD);
        var second = request(106L, "trainer.four", 45L, WorkloadAction.ADD);
        var cancellation = request(105L, "trainer.four", 60L, WorkloadAction.DELETE);

        service.process(first);
        service.process(second);
        service.process(cancellation);

        var summary = service.getMonthlySummary("trainer.four", 2027, 1);

        assertEquals(45L, summary.trainingSummaryDuration());
    }

    @Test
    void shouldNotDeleteSameTrainingTwice() {
        var training = request(107L, "trainer.five", 60L, WorkloadAction.ADD);
        var cancellation = request(107L, "trainer.five", 60L, WorkloadAction.DELETE);

        service.process(training);
        service.process(cancellation);
        service.process(cancellation);

        var summary = service.getMonthlySummary("trainer.five", 2027, 1);

        assertEquals(0L, summary.trainingSummaryDuration());
    }

    @Test
    void shouldReturnZeroForMonthWithoutTrainings() {
        var request = request(108L, "trainer.six", 60L, WorkloadAction.ADD);

        service.process(request);

        var summary = service.getMonthlySummary("trainer.six", 2027, 2);

        assertEquals(0L, summary.trainingSummaryDuration());
    }

    @Test
    void shouldRejectDeletionOfUnknownTraining() {
        var request = request(999L, "unknown.trainer", 60L, WorkloadAction.DELETE);

        assertThrows(TrainingNotFoundException.class, () -> service.process(request));
    }

    @Test
    void shouldRejectInvalidMonth() {
        String username = "trainer.one";

        assertThrows(IllegalArgumentException.class, () -> service.getMonthlySummary(username, 2027, 13));
    }

    private TrainerWorkloadRequest request(Long trainingId, String username, Long duration, WorkloadAction action) {
        return new TrainerWorkloadRequest(
                trainingId,
                username,
                "James",
                "Bond",
                true,
                LocalDate.of(2027, 1, 15),
                duration,
                action);
    }
}
