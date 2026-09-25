package com.ticketflow.ticket.client;

import com.ticketflow.ticket.dto.request.PaymentRequest;
import com.ticketflow.ticket.dto.response.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", url = "${payment.service.url:http://payment-service:8081}")
public interface PaymentClient {
    
    @PostMapping("/api/payments/process")
    PaymentResponse processPayment(@RequestBody PaymentRequest request);
}
