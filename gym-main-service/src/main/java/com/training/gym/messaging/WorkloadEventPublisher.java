package com.training.gym.messaging;

import com.training.gym.web.dto.request.TrainerWorkloadRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkloadEventPublisher {

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void publish(TrainerWorkloadRequest request) {
        String transactionId = MDC.get("transactionId");

        if (transactionId == null) {
            transactionId = UUID.randomUUID().toString();
        }

        jdbc.update("""
            INSERT INTO workload_outbox (trainer_username, transaction_id, payload)
            VALUES (?, ?, ?)
            """, request.trainerUsername(), transactionId, mapper.writeValueAsString(request));

        log.info("Workload event queued: trainingId={}, action={}", request.trainingId(), request.action());
    }
}

