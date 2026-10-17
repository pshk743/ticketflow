package com.ticketflow.processor.api.client;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ChargeStatusResponse;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-processor-service", url = "${feign.processor.url:http://localhost:8083}")
public interface ProcessorClient {

    @PostMapping("/api/processor/charge")
    ProcessPaymentResponse charge(@RequestBody ProcessPaymentRequest request);

    @GetMapping("/api/processor/charges/{idempotencyKey}")
    ChargeStatusResponse getChargeStatus(@PathVariable("idempotencyKey") String idempotencyKey);
}
