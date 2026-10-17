package com.ticketflow.processor.repository;

import com.ticketflow.processor.entity.ChargeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChargeRepository extends JpaRepository<ChargeEntity, Long> {
    Optional<ChargeEntity> findByIdempotencyKey(String idempotencyKey);
}
