package com.ticketflow.payment.client;

import com.ticketflow.payment.exception.DownstreamServiceException;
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
        log.warn("Payment processor temporarily unavailable for request: {}, error: {}", request, ex.getMessage());
        throw new DownstreamServiceException("payment-processor", "Payment processor temporarily unavailable", ex);
    }
}