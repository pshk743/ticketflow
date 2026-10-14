package com.ticketflow.payment.service;

import com.gruelbox.transactionoutbox.TransactionOutbox;
import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.mapper.PaymentResponseMapper;
import com.ticketflow.payment.outbox.TicketPaidOutboxHandler;
import com.ticketflow.payment.repository.TransactionRepository;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentTransactionService {

    private final TransactionRepository transactionRepository;
    private final PaymentResponseMapper paymentResponseMapper;
    private final TransactionOutbox transactionOutbox;

    @Transactional
    public PaymentResponse persistPaymentAndScheduleTicketPaid(PaymentProcessRequest request,
                                                               ProcessPaymentResponse response) {
        TransactionEntity transaction = TransactionEntity.builder()
                .userId(request.userId())
                .ticketId(request.ticketId())
                .amount(request.amount())
                .paymentMethod(request.paymentMethod())
                .success(response.success())
                .transactionId(response.transactionId())
                .build();
        transactionRepository.save(transaction);

        if (response.success()) {
            transactionOutbox.schedule(TicketPaidOutboxHandler.class)
                    .markTicketPaid(request.ticketId());
            log.info("Payment saved and ticket PAID scheduled via outbox: ticketId={}, userId={}, txId={}",
                    request.ticketId(), request.userId(), response.transactionId());
        } else {
            log.info("Payment saved without ticket update (processor unsuccessful): ticketId={}, txId={}",
                    request.ticketId(), response.transactionId());
        }

        return paymentResponseMapper.toPaymentResponse(transaction);
    }

    @Transactional
    public PaymentResponse persistFailedPayment(PaymentProcessRequest request) {
        TransactionEntity failedTransaction = TransactionEntity.builder()
                .userId(request.userId())
                .ticketId(request.ticketId())
                .amount(request.amount())
                .paymentMethod(request.paymentMethod())
                .success(false)
                .transactionId("FAILED-" + System.currentTimeMillis())
                .build();
        transactionRepository.save(failedTransaction);
        return paymentResponseMapper.toPaymentResponse(failedTransaction);
    }
}
