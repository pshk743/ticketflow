package com.ticketflow.payment.client;

import com.ticketflow.payment.dto.request.ProcessorPaymentRequest;
import com.ticketflow.payment.dto.response.ProcessorPaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-processor", url = "${processor.url}")
public interface ProcessorClient {

    @PostMapping("/api/processor/process")
    ProcessorPaymentResponse processPayment(@RequestBody ProcessorPaymentRequest request);
}
