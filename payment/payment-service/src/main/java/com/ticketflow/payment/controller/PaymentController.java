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
    public PaymentResponse processPayment(@Valid @RequestBody PaymentProcessRequest request) {
        log.info("Received payment request: ticketId={}, amount={}, method={}", 
            request.ticketId(), request.amount(), request.paymentMethod());
        return paymentService.processPayment(request.ticketId(), request.amount(), request.paymentMethod());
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
