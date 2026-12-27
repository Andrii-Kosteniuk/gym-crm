package com.training.gym.messaging;

import jakarta.jms.Message;
import org.junit.jupiter.api.Test;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkloadJmsSenderTest {
    private final JmsTemplate jms = mock(JmsTemplate.class);
    private final WorkloadJmsSender sender = new WorkloadJmsSender(jms);
    private static final String QUEUE = "gym.trainer-workload.v1";

    WorkloadJmsSenderTest() {
        ReflectionTestUtils.setField(sender, "queue", QUEUE);
    }

    @Test
    void shouldSendJsonWithEventHeaders() throws Exception {
        // Arrange
        var captor = ArgumentCaptor.forClass(MessagePostProcessor.class);
        Message message = mock(Message.class);
        // Act
        sender.send(42L, "bond.bond", "tx-1", "{}");
        // Assert
        verify(jms).convertAndSend(eq(QUEUE), eq("{}"), captor.capture());
        assertSame(message, captor.getValue().postProcessMessage(message));
        verify(message).setStringProperty("eventId", "42");
        verify(message).setStringProperty("transactionId", "tx-1");
        verify(message).setStringProperty("JMSXGroupID", "bond.bond");
    }

    @Test
    void shouldPropagateBrokerFailure() {
        // Arrange
        JmsException failure = new JmsException("Broker unavailable") {};
        doThrow(failure).when(jms).convertAndSend(eq(QUEUE), eq("{}"), any(MessagePostProcessor.class));
        // Act & Assert
        assertSame(failure, assertThrows(JmsException.class,
                () -> sender.send(42L, "bond.bond", "tx-1", "{}")));
    }
}
