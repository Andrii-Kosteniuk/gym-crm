package com.epam.training.workload.config;

import jakarta.jms.ConnectionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;

@Configuration
@EnableJms
@Slf4j
public class WorkloadJmsConfig {

    @Bean
    public DefaultJmsListenerContainerFactory workloadListenerFactory(
            ConnectionFactory connectionFactory,
            @Value("${gym.messaging.concurrency}")
            String concurrency,
            @Value("${gym.messaging.listener-enabled}")
            boolean enabled) {

        var factory = new DefaultJmsListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);
        factory.setSessionTransacted(true);
        factory.setConcurrency(concurrency);
        factory.setAutoStartup(enabled);

        factory.setErrorHandler(ex -> log.error("Workload listener failed", ex));

        return factory;
    }
}
