package com.ticketflow.payment.worker;

import com.ticketflow.payment.service.PaymentReconcileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PendingPaymentReconcileWorker {

    private final PaymentReconcileService paymentReconcileService;

    @Scheduled(fixedDelayString = "${app.payment.stale-check-interval-ms:60000}")
    public void reconcileScheduled() {
        paymentReconcileService.reconcilePendingPayments();
    }
}
