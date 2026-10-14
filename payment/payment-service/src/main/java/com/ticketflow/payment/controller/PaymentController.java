package com.ticketflow.payment.controller;

import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.exception.ForbiddenAccessException;
import com.ticketflow.payment.exception.InvalidPaymentDataException;
import com.ticketflow.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public PaymentResponse processPayment(@Valid @RequestBody PaymentProcessRequest request,
                                          @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {
        Long userId = resolveUserId(currentUserId, request.userId());
        PaymentProcessRequest effectiveRequest = new PaymentProcessRequest(
                userId,
                request.ticketId(),
                request.amount(),
                request.paymentMethod()
        );

        log.info("Received payment request: userId={}, ticketId={}, amount={}, method={}",
                effectiveRequest.userId(), effectiveRequest.ticketId(),
                effectiveRequest.amount(), effectiveRequest.paymentMethod());
        return paymentService.processPayment(effectiveRequest);
    }

    @GetMapping("/{id}")
    public PaymentResponse getPayment(@PathVariable("id") Long id) {
        log.info("Fetching payment by id: {}", id);
        return paymentService.getPaymentById(id);
    }

    @GetMapping("/history")
    public List<TransactionResponse> getPaymentHistory() {
        log.info("Fetching all transactions");
        return paymentService.getAllTransactions();
    }

    private Long resolveUserId(Long currentUserId, Long requestUserId) {
        if (currentUserId != null) {
            if (requestUserId != null && !currentUserId.equals(requestUserId)) {
                log.warn("User {} tried to pay as user {}", currentUserId, requestUserId);
                throw new ForbiddenAccessException("You can only pay with your own account");
            }
            return currentUserId;
        }
        if (requestUserId == null) {
            throw new InvalidPaymentDataException("userId is required");
        }
        return requestUserId;
    }
}
