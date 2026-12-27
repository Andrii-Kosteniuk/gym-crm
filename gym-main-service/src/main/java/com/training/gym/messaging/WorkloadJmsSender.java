package com.training.gym.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkloadJmsSender {

    private final JmsTemplate jmsTemplate;

    @Value("${gym.messaging.workload-queue}")
    private String queue;

    public void send(long id, String trainerUsername, String transactionId, String payload ){

        jmsTemplate.convertAndSend(queue, payload, message -> {

            message.setStringProperty("transactionId",  transactionId);
            message.setStringProperty("eventId", Long.toString(id));
            message.setStringProperty("JMSXGroupID", trainerUsername);

            return message;
        });
    }

}
