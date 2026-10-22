package com.ticketflow.payment.outbox;

import com.ticketflow.payment.kafka.TicketEventProducer;
import com.ticketflow.payment.kafka.TicketPaymentEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketPaidOutboxHandler {

    private final TicketEventProducer ticketEventProducer;

    public void markTicketPaid(Long ticketId) {
        log.info("Outbox: publishing ticket PAID event - ticketId={}", ticketId);
        ticketEventProducer.send(TicketPaymentEventType.PAID, ticketId);
        log.info("Outbox: ticket PAID event published - ticketId={}", ticketId);
    }
}
