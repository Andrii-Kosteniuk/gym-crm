package com.epam.training.workload.messaging;

import com.epam.training.workload.service.TrainerWorkloadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkloadEventListenerTest {

    private final TrainerWorkloadService service = mock(TrainerWorkloadService.class);
    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final ObjectMapper mapper = new ObjectMapper();
    private final WorkloadEventListener listener = new WorkloadEventListener(service, mapper, factory.getValidator());

    @AfterEach
    void cleanUp() {
        factory.close();
        MDC.clear();
    }

    @Test
    void rejectsMissingRequiredFields() {
        // Arrange
        String payload = "{\"trainingId\":1}";

        // Act & Assert
        assertThrows(ConstraintViolationException.class, () -> listener.receive(payload, "tx"));
        verifyNoInteractions(service);
        assertNull(MDC.get("transactionId"));
    }

}
