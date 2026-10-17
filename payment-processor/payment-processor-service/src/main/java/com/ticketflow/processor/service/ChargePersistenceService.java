package com.ticketflow.processor.service;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import com.ticketflow.processor.entity.ChargeEntity;
import com.ticketflow.processor.factory.ChargeFactory;
import com.ticketflow.processor.repository.ChargeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChargePersistenceService {

    private final ChargeRepository chargeRepository;
    private final ChargeFactory chargeFactory;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ProcessPaymentResponse insertNew(ProcessPaymentRequest request) {
        boolean success = Math.random() > 0.1;
        ChargeEntity charge = chargeFactory.createCharge(request, success);

        chargeRepository.saveAndFlush(charge);
        log.info("Charge executed: key={}, ticketId={}, success={}, transactionId={}",
                request.idempotencyKey(), request.ticketId(), success, charge.getTransactionId());
        return new ProcessPaymentResponse(success, charge.getTransactionId());
    }
}
