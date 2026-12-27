package com.epam.training.workload.messaging;
import com.epam.training.workload.config.WorkloadJmsConfig;
import jakarta.jms.ConnectionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.jms.config.SimpleJmsListenerEndpoint;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkloadJmsConfigTest {
    @Test
    void shouldConfigureTransactionsAndConcurrency() {
        // Arrange
        var connectionFactory = mock(ConnectionFactory.class);
        var factory = new WorkloadJmsConfig().workloadListenerFactory(connectionFactory, "2-4", false);
        var endpoint = new SimpleJmsListenerEndpoint();
        endpoint.setId("test"); endpoint.setDestination("test.queue");
        endpoint.setMessageListener(message -> {});
        // Act
        var container = factory.createListenerContainer(endpoint);
        // Assert
        assertTrue(container.isSessionTransacted());
        assertEquals(2, container.getConcurrentConsumers());
        assertEquals(4, container.getMaxConcurrentConsumers());
        assertFalse(container.isAutoStartup());
        assertSame(connectionFactory, container.getConnectionFactory());
    }
}
