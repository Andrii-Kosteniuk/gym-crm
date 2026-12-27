package com.training.gym.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class WorkloadOutboxRelay {

    public static final String TRANSACTION_ID = "transactionId";
    private final JdbcTemplate jdbc;
    private final WorkloadJmsSender sender;

    @Transactional
    public boolean sendNext() {
        var pendingEvent = jdbc.query("""
            SELECT id, trainer_username, transaction_id, payload
            FROM workload_outbox
            WHERE published_at IS NULL
            ORDER BY id
            LIMIT 1 FOR UPDATE
            """, (rs, row) -> new OutboxEvent(rs.getLong("id"),
                rs.getString("trainer_username"), rs.getString("transaction_id"),
                rs.getString("payload")));

        if (pendingEvent.isEmpty()) {
            return false;
        }

        OutboxEvent event = pendingEvent.getFirst();
        String transactionId = MDC.get(TRANSACTION_ID);
        MDC.put(TRANSACTION_ID, event.transactionId());
        try {
            sender.send(event.id(), event.trainerUsername(), event.transactionId(), event.payload());

            jdbc.update("UPDATE workload_outbox SET published_at = CURRENT_TIMESTAMP WHERE id = ?", event.id());
            log.info("Workload event sent: eventId={}", event.id());
            return true;
        } finally {
            if (transactionId == null) MDC.remove(TRANSACTION_ID);
            else MDC.put(TRANSACTION_ID, transactionId);
        }
    }

    private record OutboxEvent(long id, String trainerUsername, String transactionId, String payload) {}
}
