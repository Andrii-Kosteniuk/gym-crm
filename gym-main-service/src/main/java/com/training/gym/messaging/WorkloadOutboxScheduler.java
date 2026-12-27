package com.training.gym.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "gym.messaging.relay-enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class WorkloadOutboxScheduler {

    private final WorkloadOutboxRelay relay;

    @Scheduled(fixedDelayString = "1000")
    public void publishPending() {
        try {
            for (int i = 0; i < 50; i++) {
                if (!relay.sendNext()) return;
            }
        } catch (RuntimeException ex) {
            log.warn("Workload outbox delivery failed; will retry", ex);
        }
    }
}
