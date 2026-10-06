package com.ticketflow.ticket.repository;

import com.ticketflow.ticket.entity.ConcertEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConcertRepository extends JpaRepository<ConcertEntity, Long> {}
