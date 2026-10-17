package com.ticketflow.processor.service;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ChargeStatusResponse;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import com.ticketflow.processor.repository.ChargeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChargeService {

    private final ChargeRepository chargeRepository;
    private final ChargePersistenceService chargePersistenceService;

    public ProcessPaymentResponse charge(ProcessPaymentRequest request) {
        return chargeRepository.findByIdempotencyKey(request.idempotencyKey())
                .map(charge -> new ProcessPaymentResponse(charge.isSuccess(), charge.getTransactionId()))
                .orElseGet(() -> createCharge(request));
    }

    private ProcessPaymentResponse createCharge(ProcessPaymentRequest request) {
        try {
            return chargePersistenceService.insertNew(request);
        } catch (DataIntegrityViolationException ex) {
            return chargeRepository.findByIdempotencyKey(request.idempotencyKey())
                    .map(charge -> new ProcessPaymentResponse(charge.isSuccess(), charge.getTransactionId()))
                    .orElseThrow(() -> ex);
        }
    }

    @Transactional(readOnly = true)
    public ChargeStatusResponse getChargeStatus(String idempotencyKey) {
        return chargeRepository.findByIdempotencyKey(idempotencyKey)
                .map(charge -> new ChargeStatusResponse(true, charge.isSuccess(), charge.getTransactionId()))
                .orElseGet(() -> new ChargeStatusResponse(false, null, null));
    }
}
