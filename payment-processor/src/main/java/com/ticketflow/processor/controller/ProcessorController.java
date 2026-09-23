package com.ticketflow.processor.controller;

import com.ticketflow.processor.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.dto.response.ProcessPaymentResponse;
import com.ticketflow.processor.service.PaymentProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/processor")
@RequiredArgsConstructor
public class ProcessorController {

    private final PaymentProcessingService paymentProcessingService;

    @PostMapping("/process")
    public ProcessPaymentResponse processPayment(
            @Valid @RequestBody ProcessPaymentRequest request) {

        log.info("Received payment request: ticketId={}, amount={}, method={}", 
            request.ticketId(), request.amount(), request.paymentMethod());
        
        return paymentProcessingService.processPayment(request);
    }
}
