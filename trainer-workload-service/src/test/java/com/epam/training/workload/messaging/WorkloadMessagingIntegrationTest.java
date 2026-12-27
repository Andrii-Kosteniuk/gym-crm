package com.epam.training.workload.messaging;

import com.epam.training.workload.dto.TrainerWorkloadRequest;
import com.epam.training.workload.dto.WorkloadAction;
import com.epam.training.workload.persistence.TrainingProcessingStatus;
import com.epam.training.workload.repository.ProcessedTrainingRepository;
import com.epam.training.workload.service.TrainerWorkloadService;
import jakarta.jms.TextMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@SpringBootTest(properties = {
        "eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
        "gym.security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "spring.h2.console.enabled=false", "gym.messaging.listener-enabled=true",
        "gym.messaging.concurrency=2-4", "spring.datasource.url=jdbc:h2:mem:messaging-it;DB_CLOSE_DELAY=-1"
})
class WorkloadMessagingIntegrationTest {
    @Container
    static final GenericContainer<?> broker = new GenericContainer<>(
            DockerImageName.parse("apache/activemq:6.2.0"))
            .withExposedPorts(61616);
    private static final String QUEUE = "gym.trainer-workload.v1";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.activemq.broker-url", () -> "tcp://" + broker.getHost() + ":" + broker.getMappedPort(61616) + "?jms.redeliveryPolicy.maximumRedeliveries=2&jms.redeliveryPolicy.initialRedeliveryDelay=100");
        registry.add("gym.messaging.workload-queue", () -> QUEUE);
    }

    @Autowired
    JmsTemplate jms;
    @Autowired
    ObjectMapper mapper;
    @Autowired
    TrainerWorkloadService service;
    @Autowired
    ProcessedTrainingRepository ledger;

    @Test
    void shouldProcessAddDuplicateAndDeleteInOrder() {
        // Arrange
        String username = "broker." + UUID.randomUUID();
        var first = event(10001L, username, 60L, WorkloadAction.ADD);
        var second = event(10002L, username, 45L, WorkloadAction.ADD);
        // Act
        send(first);
        send(first);
        send(second);
        // Assert
        awaitDuration(username, 105L);
        // Act
        send(event(10001L, username, 60L, WorkloadAction.DELETE));
        send(event(10001L, username, 60L, WorkloadAction.DELETE));
        send(event(10003L, username, 10L, WorkloadAction.ADD));
        // Assert: final marker ensures preceding duplicates were consumed
        awaitDuration(username, 55L);
        assertEquals(TrainingProcessingStatus.DELETED, ledger.findByTrainingId(10001L).orElseThrow().getStatus());
    }

    @Test
    void shouldRouteInvalidJsonToDeadLetterQueue() {
        // Arrange
        String invalid = "invalid-json-" + UUID.randomUUID();
        // Act
        jms.convertAndSend(QUEUE, invalid);
        // Assert
        await().atMost(Duration.ofSeconds(30)).until(() -> Boolean.TRUE.equals(jms.browse("ActiveMQ.DLQ", (session, browser) -> {
            var messages = browser.getEnumeration();
            while (messages.hasMoreElements()) {
                if (messages.nextElement() instanceof TextMessage text && invalid.equals(text.getText()))
                    return true;
            }
            return false;
        })));
    }

    @Test
    void shouldProcessDifferentTrainerGroups() {
        // Arrange
        String first = "first." + UUID.randomUUID(), second = "second." + UUID.randomUUID();
        // Act
        send(event(10004L, first, 30L, WorkloadAction.ADD));
        send(event(10005L, second, 90L, WorkloadAction.ADD));
        // Assert
        awaitDuration(first, 30L);
        awaitDuration(second, 90L);
    }

    private void send(TrainerWorkloadRequest event) {
        jms.convertAndSend(QUEUE, mapper.writeValueAsString(event), message -> {
            message.setStringProperty("JMSXGroupID", event.trainerUsername());
            return message;
        });
    }

    private void awaitDuration(String username, long duration) {
        await().ignoreException(com.epam.training.workload.exception.TrainerWorkloadNotFoundException.class)
                .atMost(Duration.ofSeconds(20)).untilAsserted(() -> assertEquals(duration, service.getMonthlySummary(username, 2027, 1).trainingSummaryDuration()));
    }

    private TrainerWorkloadRequest event(long id, String username, long duration, WorkloadAction action) {
        return new TrainerWorkloadRequest(id, username, "james", "Bond", true, LocalDate.of(2027, 1, 15), duration, action);
    }
}
