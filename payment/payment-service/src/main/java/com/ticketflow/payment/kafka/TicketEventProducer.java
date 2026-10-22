package com.ticketflow.payment.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketEventProducer {

    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void send(TicketPaymentEventType type, Long ticketId) {
        String key = String.valueOf(ticketId);
        String payload = type.name() + ":" + ticketId;
        try {
            kafkaTemplate.send(KafkaTopics.TICKET_PAYMENT_EVENTS, key, payload)
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (Exception ex) {
            log.error("Kafka send failed: topic={}, type={}, ticketId={}, error={}",
                    KafkaTopics.TICKET_PAYMENT_EVENTS, type, ticketId, ex.getMessage());
            throw new IllegalStateException(
                    "Failed to publish Kafka event to topic " + KafkaTopics.TICKET_PAYMENT_EVENTS, ex);
        }
    }
}
