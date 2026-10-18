package com.ticketflow.payment.service;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.payment.client.ProcessorServiceClient;
import com.ticketflow.payment.client.TicketServiceClient;
import com.ticketflow.payment.client.UserServiceClient;
import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.mapper.TransactionResponseMapper;
import com.ticketflow.payment.mapper.PaymentResponseMapper;
import com.ticketflow.payment.mapper.ProcessorRequestMapper;
import com.ticketflow.payment.exception.DownstreamServiceException;
import com.ticketflow.payment.exception.ForbiddenAccessException;
import com.ticketflow.payment.exception.InvalidPaymentDataException;
import com.ticketflow.payment.exception.PaymentConflictException;
import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final ProcessorServiceClient processorServiceClient;
    private final TicketServiceClient ticketServiceClient;
    private final UserServiceClient userServiceClient;
    private final TransactionResponseMapper transactionResponseMapper;
    private final PaymentResponseMapper paymentResponseMapper;
    private final ProcessorRequestMapper processorRequestMapper;
    private final TransactionRepository transactionRepository;
    private final PaymentTransactionService paymentTransactionService;

    public PaymentResponse processPayment(Long userId, PaymentProcessRequest request) {
        userServiceClient.getUserById(userId);

        TicketResponse ticket = ticketServiceClient.getTicket(request.ticketId());

        if (!"RESERVED".equals(ticket.status())) {
            log.warn("Payment failed: ticket not reserved - ticketId={}, status={}", request.ticketId(), ticket.status());
            throw new IllegalStateException("Ticket must be reserved first. Current status: " + ticket.status());
        }

        if (ticket.userId() == null || !ticket.userId().equals(userId)) {
            log.warn("Payment failed: ticket reserved by another user - ticketId={}, ticketUserId={}, requestUserId={}",
                    request.ticketId(), ticket.userId(), userId);
            throw new ForbiddenAccessException("You can only pay for your own reserved ticket");
        }

        if (ticket.price().compareTo(request.amount()) != 0) {
            log.warn("Payment failed: amount mismatch - expected={}, received={}, ticketId={}",
                    ticket.price(), request.amount(), request.ticketId());
            throw new IllegalArgumentException("Amount mismatch. Expected: " + ticket.price() + ", received: " + request.amount());
        }

        TransactionEntity pending = paymentTransactionService.createPendingPayment(userId, request);
        boolean ticketPaymentStarted = false;

        try {
            ticketServiceClient.startPayment(request.ticketId());
            ticketPaymentStarted = true;

            ProcessPaymentRequest processorRequest = processorRequestMapper.toProcessPaymentRequest(
                    request, pending.getIdempotencyKey());
            ProcessPaymentResponse response = processorServiceClient.charge(processorRequest);

            if (response.success()) {
                return paymentTransactionService.completeSuccessfulPayment(pending.getId(), response);
            }

            PaymentResponse failed = paymentTransactionService.markFailed(
                    pending.getId(),
                    response.transactionId() != null ? response.transactionId() : "FAILED-" + pending.getId()
            );
            safeAbortTicket(request.ticketId());
            return failed;

        } catch (DownstreamServiceException e) {
            if (!ticketPaymentStarted) {
                paymentTransactionService.markFailed(pending.getId(), "FAILED-" + pending.getId());
            } else {
                log.warn("Downstream failure after payment start, leaving PENDING for reconciliation: ticketId={}",
                        request.ticketId());
            }
            throw e;
        } catch (PaymentConflictException | ForbiddenAccessException | InvalidPaymentDataException e) {
            paymentTransactionService.markFailed(pending.getId(), "FAILED-" + pending.getId());
            if (ticketPaymentStarted) {
                safeAbortTicket(request.ticketId());
            }
            throw e;
        } catch (Exception e) {
            log.error("Payment processing error: userId={}, ticketId={}, reason={}",
                    userId, request.ticketId(), e.getMessage());
            if (ticketPaymentStarted) {
                log.warn("Unexpected error after payment start, leaving PENDING for reconciliation: ticketId={}",
                        request.ticketId());
                throw new DownstreamServiceException("payment-service", "Payment interrupted, pending reconciliation", e);
            }
            return paymentTransactionService.markFailed(pending.getId(), "FAILED-" + pending.getId());
        }
    }

    private void safeAbortTicket(Long ticketId) {
        try {
            ticketServiceClient.abortPayment(ticketId);
        } catch (Exception ex) {
            log.warn("Failed to abort ticket payment state: ticketId={}, error={}", ticketId, ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllOrderByCreatedAtDesc().stream()
            .map(transactionResponseMapper::toTransactionResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        TransactionEntity transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
        return paymentResponseMapper.toPaymentResponse(transaction);
    }
}
