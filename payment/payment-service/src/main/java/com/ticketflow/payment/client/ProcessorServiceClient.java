package com.ticketflow.payment.client;

import com.ticketflow.processor.api.client.ProcessorClient;
import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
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

    @CircuitBreaker(name = "payment-processor", fallbackMethod = "processPaymentFallback")
    public ProcessPaymentResponse processPayment(ProcessPaymentRequest request) {
        log.debug("Processing payment request: {}", request);
        return processorClient.processPayment(request);
    }

    private ProcessPaymentResponse processPaymentFallback(ProcessPaymentRequest request, Exception ex) {
        log.error("Payment processor fallback triggered for request: {}, error: {}", request, ex.getMessage());
        throw new RuntimeException("Payment processor is temporarily unavailable, please try again later");
    }
}