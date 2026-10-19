package com.ticketflow.payment.outbox;

import com.ticketflow.payment.client.TicketServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketAbortOutboxHandler {

    private final TicketServiceClient ticketServiceClient;

    public void abortPayment(Long ticketId) {
        log.info("Outbox: aborting ticket payment - ticketId={}", ticketId);
        ticketServiceClient.abortPayment(ticketId);
        log.info("Outbox: ticket payment aborted - ticketId={}", ticketId);
    }
}
