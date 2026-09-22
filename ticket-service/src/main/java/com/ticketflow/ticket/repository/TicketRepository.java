package com.ticketflow.ticket.repository;

import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketState;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<TicketEntity, Long> {

    @EntityGraph(attributePaths = "concert")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TicketEntity t WHERE t.id = :id")
    Optional<TicketEntity> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT t FROM TicketEntity t JOIN FETCH t.concert WHERE t.userId = :userId")
    List<TicketEntity> findByUserIdWithConcert(@Param("userId") Long userId);

    @Query("SELECT t FROM TicketEntity t JOIN FETCH t.concert WHERE t.id = :id")
    Optional<TicketEntity> findByIdWithConcert(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE TicketEntity t
           SET t.status = :available,
               t.userId = NULL,
               t.reservedUntil = NULL
         WHERE t.status = :reserved
           AND t.reservedUntil < :now
    """)
    int releaseExpiredReservations(@Param("reserved") TicketState reserved,
                                   @Param("available") TicketState available,
                                   @Param("now") LocalDateTime now);

    @Query("SELECT t FROM TicketEntity t JOIN FETCH t.concert WHERE t.concert.id = :concertId ORDER BY t.sector ASC, t.rowNumber ASC, t.seatInRow ASC")
    List<TicketEntity> findByConcertIdOrderBySectorAscRowNumberAscSeatInRowAsc(@Param("concertId") Long concertId);

    long countByConcertIdAndStatus(Long concertId, TicketState status);
    
    boolean existsByConcertId(Long concertId);
}