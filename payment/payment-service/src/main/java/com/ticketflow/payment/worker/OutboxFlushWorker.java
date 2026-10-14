package com.ticketflow.payment.worker;

import com.gruelbox.transactionoutbox.TransactionOutbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxFlushWorker {

    private final TransactionOutbox transactionOutbox;

    @Scheduled(fixedDelayString = "${outbox.flush-interval-ms:60000}")
    public void flush() {
        log.debug("Outbox worker: flushing pending entries");
        transactionOutbox.flush();
    }
}
