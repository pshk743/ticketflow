package com.ticketflow.payment.controller;

import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.dto.response.TransactionResponse;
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
                                          @RequestHeader("X-User-Id") Long userId) {
        log.info("Received payment request: userId={}, ticketId={}, amount={}, method={}",
                userId, request.ticketId(), request.amount(), request.paymentMethod());
        return paymentService.processPayment(userId, request);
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
}
