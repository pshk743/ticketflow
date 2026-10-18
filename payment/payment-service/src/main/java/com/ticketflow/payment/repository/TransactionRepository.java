package com.ticketflow.payment.repository;

import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    @Query("SELECT t FROM TransactionEntity t ORDER BY t.createdAt DESC")
    List<TransactionEntity> findAllOrderByCreatedAtDesc();

    Optional<TransactionEntity> findByActiveTicketId(Long activeTicketId);

    List<TransactionEntity> findByStatusAndCreatedAtBefore(PaymentStatus status, LocalDateTime createdAt);
}
