package com.ticketflow.payment.service;

import com.gruelbox.transactionoutbox.TransactionOutbox;
import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.enums.PaymentEvent;
import com.ticketflow.payment.enums.PaymentStatus;
import com.ticketflow.payment.exception.PaymentConflictException;
import com.ticketflow.payment.factory.TransactionFactory;
import com.ticketflow.payment.mapper.PaymentResponseMapper;
import com.ticketflow.payment.outbox.TicketAbortOutboxHandler;
import com.ticketflow.payment.outbox.TicketPaidOutboxHandler;
import com.ticketflow.payment.repository.TransactionRepository;
import com.ticketflow.payment.statemachine.PaymentStateMachine;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentTransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionFactory transactionFactory;
    private final PaymentStateMachine paymentStateMachine;
    private final PaymentResponseMapper paymentResponseMapper;
    private final TransactionOutbox transactionOutbox;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TransactionEntity createPendingPayment(Long userId, PaymentProcessRequest request) {
        transactionRepository.findByActiveTicketId(request.ticketId()).ifPresent(existing -> {
            if (existing.getStatus() == PaymentStatus.SUCCESS) {
                throw new PaymentConflictException("Ticket already paid: " + request.ticketId());
            }
            throw new PaymentConflictException("Payment already in progress for ticket: " + request.ticketId());
        });

        TransactionEntity transaction = transactionFactory.createPending(userId, request);

        try {
            return transactionRepository.saveAndFlush(transaction);
        } catch (DataIntegrityViolationException ex) {
            throw new PaymentConflictException("Payment already in progress for ticket: " + request.ticketId());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public PaymentResponse completeSuccessfulPayment(Long transactionDbId, ProcessPaymentResponse response) {
        TransactionEntity transaction = transactionRepository.findById(transactionDbId)
                .orElseThrow(() -> new IllegalStateException("Transaction not found: " + transactionDbId));

        if (transaction.getStatus() == PaymentStatus.SUCCESS) {
            return paymentResponseMapper.toPaymentResponse(transaction);
        }

        transaction.setTransactionId(response.transactionId());
        paymentStateMachine.apply(transaction, PaymentEvent.COMPLETE);
        transactionRepository.save(transaction);

        transactionOutbox.schedule(TicketPaidOutboxHandler.class)
                .markTicketPaid(transaction.getTicketId());

        log.info("Payment saved and ticket PAID scheduled via outbox: ticketId={}, userId={}, txId={}",
                transaction.getTicketId(), transaction.getUserId(), response.transactionId());

        return paymentResponseMapper.toPaymentResponse(transaction);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public PaymentResponse markFailed(Long transactionDbId, String transactionId) {
        TransactionEntity transaction = transactionRepository.findById(transactionDbId)
                .orElseThrow(() -> new IllegalStateException("Transaction not found: " + transactionDbId));

        if (transaction.getStatus() == PaymentStatus.SUCCESS
                || transaction.getStatus() == PaymentStatus.FAILED) {
            return paymentResponseMapper.toPaymentResponse(transaction);
        }

        if (transactionId != null) {
            transaction.setTransactionId(transactionId);
        }
        paymentStateMachine.apply(transaction, PaymentEvent.FAIL);
        transactionRepository.save(transaction);

        transactionOutbox.schedule(TicketAbortOutboxHandler.class)
                .abortPayment(transaction.getTicketId());

        log.info("Payment marked FAILED and ticket abort scheduled via outbox: ticketId={}, txId={}",
                transaction.getTicketId(), transaction.getTransactionId());
        return paymentResponseMapper.toPaymentResponse(transaction);
    }
}
