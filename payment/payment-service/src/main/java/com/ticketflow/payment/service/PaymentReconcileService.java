package com.ticketflow.payment.service;

import com.ticketflow.payment.client.ProcessorServiceClient;
import com.ticketflow.payment.client.TicketServiceClient;
import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.enums.PaymentStatus;
import com.ticketflow.payment.exception.DownstreamServiceException;
import com.ticketflow.payment.repository.TransactionRepository;
import com.ticketflow.processor.api.dto.response.ChargeStatusResponse;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentReconcileService {

    private final TransactionRepository transactionRepository;
    private final PaymentTransactionService paymentTransactionService;
    private final ProcessorServiceClient processorServiceClient;
    private final TicketServiceClient ticketServiceClient;

    @Value("${app.payment.reconcile-grace-seconds:30}")
    private int reconcileGraceSeconds;

    @Value("${app.payment.pending-ttl-minutes:10}")
    private int pendingTtlMinutes;

    public void reconcilePendingPayments() {
        LocalDateTime graceThreshold = LocalDateTime.now().minusSeconds(reconcileGraceSeconds);
        List<TransactionEntity> pending = transactionRepository.findByStatusAndCreatedAtBefore(
                PaymentStatus.PENDING, graceThreshold);

        for (TransactionEntity tx : pending) {
            reconcileOne(tx);
        }
    }

    private void reconcileOne(TransactionEntity tx) {
        try {
            ChargeStatusResponse status = processorServiceClient.getChargeStatus(tx.getIdempotencyKey());

            if (!status.found()) {
                if (tx.getCreatedAt().isBefore(LocalDateTime.now().minusMinutes(pendingTtlMinutes))) {
                    paymentTransactionService.markFailed(tx.getId(), "FAILED-NO-CHARGE-" + tx.getId());
                    safeAbortTicket(tx.getTicketId());
                    log.info("Reconcile: no charge found, payment failed: txId={}, ticketId={}",
                            tx.getId(), tx.getTicketId());
                } else {
                    log.debug("Reconcile: charge not found yet, keep PENDING: txId={}", tx.getId());
                }
                return;
            }

            if (Boolean.TRUE.equals(status.success())) {
                paymentTransactionService.completeSuccessfulPayment(
                        tx.getId(),
                        new ProcessPaymentResponse(true, status.transactionId())
                );
                log.info("Reconcile: charge succeeded, payment completed: txId={}, ticketId={}, processorTx={}",
                        tx.getId(), tx.getTicketId(), status.transactionId());
                return;
            }

            paymentTransactionService.markFailed(
                    tx.getId(),
                    status.transactionId() != null ? status.transactionId() : "FAILED-" + tx.getId()
            );
            safeAbortTicket(tx.getTicketId());
            log.info("Reconcile: charge failed, payment failed: txId={}, ticketId={}",
                    tx.getId(), tx.getTicketId());

        } catch (DownstreamServiceException ex) {
            log.warn("Reconcile: processor unavailable, keep PENDING: txId={}, error={}",
                    tx.getId(), ex.getMessage());
        } catch (Exception ex) {
            log.warn("Reconcile failed for txId={}: {}", tx.getId(), ex.getMessage());
        }
    }

    private void safeAbortTicket(Long ticketId) {
        try {
            ticketServiceClient.abortPayment(ticketId);
        } catch (Exception ex) {
            log.warn("Reconcile: failed to abort ticket {}: {}", ticketId, ex.getMessage());
        }
    }
}
