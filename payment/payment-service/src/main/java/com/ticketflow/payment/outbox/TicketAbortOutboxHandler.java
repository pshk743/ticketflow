package com.ticketflow.payment.outbox;

import com.ticketflow.payment.kafka.KafkaTopics;
import com.ticketflow.payment.kafka.TicketEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketAbortOutboxHandler {

    private final TicketEventProducer ticketEventProducer;

    public void abortPayment(Long ticketId) {
        log.info("Outbox: publishing ticket ABORT event - ticketId={}", ticketId);
        ticketEventProducer.send(KafkaTopics.TICKET_ABORT, ticketId);
        log.info("Outbox: ticket ABORT event published - ticketId={}", ticketId);
    }
}
