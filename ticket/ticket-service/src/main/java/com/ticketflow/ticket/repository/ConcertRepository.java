package com.ticketflow.ticket.repository;

import com.ticketflow.ticket.entity.ConcertEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConcertRepository extends JpaRepository<ConcertEntity, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ConcertEntity c SET c.views = c.views + 1 WHERE c.id = :id")
    int incrementViews(@Param("id") Long id);
}
