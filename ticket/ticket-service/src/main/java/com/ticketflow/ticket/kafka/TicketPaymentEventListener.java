package com.ticketflow.ticket.kafka;

import com.ticketflow.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketPaymentEventListener {

    private final TicketService ticketService;

    @KafkaListener(
            topics = KafkaTopics.TICKET_PAYMENT_EVENTS,
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "2"
    )
    public void onTicketPaymentEvent(String payload) {
        ParsedEvent event = parse(payload);
        log.info("Kafka: received {} event - ticketId={}", event.type(), event.ticketId());

        switch (event.type()) {
            case PAID -> {
                ticketService.pay(event.ticketId());
                log.info("Kafka: ticket marked PAID - ticketId={}", event.ticketId());
            }
            case ABORT -> {
                ticketService.abortPayment(event.ticketId());
                log.info("Kafka: ticket payment aborted - ticketId={}", event.ticketId());
            }
        }
    }

    private ParsedEvent parse(String payload) {
        String[] parts = payload.trim().split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid ticket payment event payload: " + payload);
        }
        try {
            TicketPaymentEventType type = TicketPaymentEventType.valueOf(parts[0]);
            Long ticketId = Long.valueOf(parts[1]);
            return new ParsedEvent(type, ticketId);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid ticket payment event payload: " + payload, ex);
        }
    }

    private record ParsedEvent(TicketPaymentEventType type, Long ticketId) {
    }
}
