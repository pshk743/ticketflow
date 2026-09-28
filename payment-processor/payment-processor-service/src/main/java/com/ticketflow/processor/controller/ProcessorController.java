package com.ticketflow.processor.controller;

import com.ticketflow.processor.api.client.ProcessorClient;
import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/processor")
@RequiredArgsConstructor
public class ProcessorController implements ProcessorClient {

    @Override
    @PostMapping("/process")
    public ProcessPaymentResponse processPayment(@Valid @RequestBody ProcessPaymentRequest request) {
        log.info("Processing payment: ticketId={}, amount={}, method={}", 
            request.ticketId(), request.amount(), request.method());

        boolean success = Math.random() > 0.1;
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
        
        log.info("Payment processed - success: {}, transactionId: {}", success, transactionId);
        
        return new ProcessPaymentResponse(success, transactionId);
    }
}


