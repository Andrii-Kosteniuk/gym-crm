package com.training.gym.messaging;

import com.training.gym.web.dto.request.TrainerWorkloadRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import static org.mockito.Mockito.*;

class WorkloadEventPublisherTest {

    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final WorkloadEventPublisher publisher = new WorkloadEventPublisher(jdbc, mapper);

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void storesJsonAndTransactionIdInOutbox() {
        // Arrange
        var event = new TrainerWorkloadRequest(1L, "bond.bond", "bond", "bond", true,
                LocalDate.of(2027, 1, 1), 60L, TrainerWorkloadRequest.WorkloadAction.ADD);
        MDC.put("transactionId", "tx-123");

        // Act
        publisher.publish(event);

        // Assert
        verify(jdbc).update(contains("INSERT INTO workload_outbox"), eq("bond.bond"),
                eq("tx-123"), eq(mapper.writeValueAsString(event)));
    }
}
