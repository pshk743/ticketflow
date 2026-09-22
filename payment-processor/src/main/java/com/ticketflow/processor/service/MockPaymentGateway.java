package com.ticketflow.processor.service;

import com.ticketflow.processor.model.PaymentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.Random;

@Slf4j
@Service
public class MockPaymentGateway {

    private final Random random = new Random();
    
    @Value("${payment.success-rate}")
    private int successRate;

    public PaymentResult processPayment() {
        boolean success = random.nextInt(100) < successRate;
        
        if (success) {
            String txId = "TXN-" + UUID.randomUUID();
            log.info("Payment SUCCESS: {}", txId);
            return new PaymentResult(true, txId);
        } else {
            log.warn("Payment FAILED");
            return new PaymentResult(false, null);
        }
    }
}
