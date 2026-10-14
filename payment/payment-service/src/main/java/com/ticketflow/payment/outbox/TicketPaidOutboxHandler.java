package com.ticketflow.payment.outbox;

import com.ticketflow.payment.client.TicketServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketPaidOutboxHandler {

    private final TicketServiceClient ticketServiceClient;

    public void markTicketPaid(Long ticketId) {
        log.info("Outbox: marking ticket as PAID - ticketId={}", ticketId);
        ticketServiceClient.payForTicket(ticketId);
        log.info("Outbox: ticket marked as PAID - ticketId={}", ticketId);
    }
}
