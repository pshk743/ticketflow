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

    @KafkaListener(topics = KafkaTopics.TICKET_PAID, groupId = "${spring.kafka.consumer.group-id}")
    public void onTicketPaid(String payload) {
        Long ticketId = parseTicketId(payload);
        log.info("Kafka: received PAID event - ticketId={}", ticketId);
        ticketService.pay(ticketId);
        log.info("Kafka: ticket marked PAID - ticketId={}", ticketId);
    }

    @KafkaListener(topics = KafkaTopics.TICKET_ABORT, groupId = "${spring.kafka.consumer.group-id}")
    public void onTicketAbort(String payload) {
        Long ticketId = parseTicketId(payload);
        log.info("Kafka: received ABORT event - ticketId={}", ticketId);
        ticketService.abortPayment(ticketId);
        log.info("Kafka: ticket payment aborted - ticketId={}", ticketId);
    }

    private Long parseTicketId(String payload) {
        try {
            return Long.valueOf(payload.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid ticketId payload: " + payload, ex);
        }
    }
}
