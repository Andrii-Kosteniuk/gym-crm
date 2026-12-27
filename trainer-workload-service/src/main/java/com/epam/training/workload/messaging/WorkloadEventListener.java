package com.epam.training.workload.messaging;

import com.epam.training.workload.dto.TrainerWorkloadRequest;
import com.epam.training.workload.service.TrainerWorkloadService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WorkloadEventListener {

    public static final String TRANSACTION_ID = "transactionId";
    private final TrainerWorkloadService service;
    private final ObjectMapper mapper;
    private final Validator validator;

    @JmsListener(
            destination = "${gym.messaging.workload-queue}",
            containerFactory = "workloadListenerFactory"
    )
    public void receive(String payload, @Header(name = TRANSACTION_ID, required = false) String transactionId) throws JsonProcessingException {
        String previous = MDC.get(TRANSACTION_ID);

        MDC.put(TRANSACTION_ID,
                transactionId == null
                        ? UUID.randomUUID().toString()
                        : transactionId
        );

        try {
            TrainerWorkloadRequest request = mapper.readValue(payload, TrainerWorkloadRequest.class);

            if (request == null) {
                throw new IllegalArgumentException("Workload message is null");
            }

            var violations = validator.validate(request);

            if (!violations.isEmpty()) {
                throw new ConstraintViolationException(violations);
            }

            service.process(request);

            log.info(
                    "Workload processed: trainingId={}, action={}",
                    request.trainingId(),
                    request.action()
            );

        } catch (RuntimeException | JsonProcessingException ex) {
            log.warn("Workload message rejected", ex);
            throw ex;
        } finally {
            if (previous == null) {
                MDC.remove(TRANSACTION_ID);
            } else {
                MDC.put(TRANSACTION_ID, previous);
            }
        }
    }
}