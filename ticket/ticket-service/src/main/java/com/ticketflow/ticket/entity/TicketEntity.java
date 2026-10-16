package com.ticketflow.ticket.entity;

import com.ticketflow.ticket.enums.TicketState;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets",
        uniqueConstraints = @UniqueConstraint(name = "uq_tickets_concert_seat",
                columnNames = {"concert_id", "seat_number"}))
@Setter
@Getter
@NoArgsConstructor
public class TicketEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concert_id", nullable = false)
    private ConcertEntity concert;

    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Column(name = "sector")
    private String sector;

    @Column(name = "row_number")
    private Integer rowNumber;

    @Column(name = "seat_in_row")
    private Integer seatInRow;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TicketState status = TicketState.AVAILABLE;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "reserved_until")
    private LocalDateTime reservedUntil;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
