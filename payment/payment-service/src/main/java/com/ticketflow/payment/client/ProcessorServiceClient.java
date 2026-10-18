package com.ticketflow.payment.client;

import com.ticketflow.payment.exception.DownstreamServiceException;
import com.ticketflow.processor.api.client.ProcessorClient;
import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ChargeStatusResponse;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessorServiceClient {

    private final ProcessorClient processorClient;

    @CircuitBreaker(name = "payment-processor", fallbackMethod = "chargeFallback")
    public ProcessPaymentResponse charge(ProcessPaymentRequest request) {
        log.debug("Charging via payment-processor: {}", request);
        return processorClient.charge(request);
    }

    @CircuitBreaker(name = "payment-processor", fallbackMethod = "getChargeStatusFallback")
    public ChargeStatusResponse getChargeStatus(String idempotencyKey) {
        log.debug("Checking charge status via payment-processor: key={}", idempotencyKey);
        return processorClient.getChargeStatus(idempotencyKey);
    }

    private ProcessPaymentResponse chargeFallback(ProcessPaymentRequest request, Exception ex) {
        log.warn("Payment processor temporarily unavailable for request: {}, error: {}", request, ex.getMessage());
        throw new DownstreamServiceException("payment-processor", "Payment processor temporarily unavailable", ex);
    }

    private ChargeStatusResponse getChargeStatusFallback(String idempotencyKey, Exception ex) {
        log.warn("Payment processor temporarily unavailable for status key={}, error: {}", idempotencyKey, ex.getMessage());
        throw new DownstreamServiceException("payment-processor", "Payment processor temporarily unavailable", ex);
    }
}
