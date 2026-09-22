package com.ticketflow.payment.controller;

import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public PaymentResponse processPayment(
            @RequestParam Long ticketId,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "CARD") String method) {
        
        log.info("Received payment request: ticketId={}, amount={}, method={}", ticketId, amount, method);
        return paymentService.processPayment(ticketId, amount, method);
    }
}
