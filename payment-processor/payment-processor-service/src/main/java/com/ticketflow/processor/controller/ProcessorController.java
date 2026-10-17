package com.ticketflow.processor.controller;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ChargeStatusResponse;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import com.ticketflow.processor.service.ChargeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/processor")
@RequiredArgsConstructor
public class ProcessorController {

    private final ChargeService chargeService;

    @PostMapping("/charge")
    public ProcessPaymentResponse charge(@Valid @RequestBody ProcessPaymentRequest request) {
        log.info("Charging payment: ticketId={}, amount={}, method={}, key={}",
            request.ticketId(), request.amount(), request.method(), request.idempotencyKey());

        ProcessPaymentResponse response = chargeService.charge(request);

        log.info("Charge result - success: {}, transactionId: {}", response.success(), response.transactionId());
        return response;
    }

    @GetMapping("/charges/{idempotencyKey}")
    public ChargeStatusResponse getChargeStatus(@PathVariable String idempotencyKey) {
        return chargeService.getChargeStatus(idempotencyKey);
    }
}
