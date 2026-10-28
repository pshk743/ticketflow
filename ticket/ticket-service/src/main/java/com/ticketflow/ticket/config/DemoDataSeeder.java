package com.ticketflow.ticket.config;

import com.ticketflow.ticket.entity.ConcertEntity;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.repository.ConcertRepository;
import com.ticketflow.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * При первом старте (пустая БД в Docker volume) кладёт демо-концерты и места.
 * Дальше данные живут в volume postgres_ticket_data — повторно не сидится.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DemoDataSeeder implements ApplicationRunner {

    private final ConcertRepository concertRepository;
    private final TicketRepository ticketRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (concertRepository.count() > 0) {
            return;
        }

        log.info("Empty ticket DB — seeding demo concerts into Docker volume...");

        ConcertEntity rock = saveConcert(
                "Rock Night",
                "Arena Hall",
                LocalDateTime.now().plusMonths(1).withHour(20).withMinute(0).withSecond(0).withNano(0));
        ConcertEntity jazz = saveConcert(
                "Jazz Evening",
                "Blue Club",
                LocalDateTime.now().plusMonths(2).withHour(19).withMinute(30).withSecond(0).withNano(0));
        ConcertEntity electronic = saveConcert(
                "Electro Pulse",
                "Neon Warehouse",
                LocalDateTime.now().plusMonths(2).withHour(22).withMinute(0).withSecond(0).withNano(0));
        ConcertEntity classical = saveConcert(
                "Symphony Night",
                "Grand Opera House",
                LocalDateTime.now().plusMonths(3).withHour(19).withMinute(0).withSecond(0).withNano(0));
        ConcertEntity indie = saveConcert(
                "Indie Sunset",
                "Open Air Park",
                LocalDateTime.now().plusMonths(4).withHour(18).withMinute(0).withSecond(0).withNano(0));

        generateSeats(rock, "A", 5, 8, new BigDecimal("1500.00"));
        generateSeats(jazz, "B", 4, 6, new BigDecimal("900.00"));
        generateSeats(electronic, "C", 6, 10, new BigDecimal("1200.00"));
        generateSeats(classical, "D", 5, 8, new BigDecimal("2500.00"));
        generateSeats(indie, "E", 4, 8, new BigDecimal("1100.00"));

        log.info("Demo data saved: concerts={}, tickets={}", concertRepository.count(), ticketRepository.count());
    }

    private ConcertEntity saveConcert(String name, String venue, LocalDateTime eventDate) {
        ConcertEntity concert = new ConcertEntity();
        concert.setName(name);
        concert.setVenue(venue);
        concert.setEventDate(eventDate);
        return concertRepository.save(concert);
    }

    private void generateSeats(ConcertEntity concert, String sector, int rows, int seatsInRow, BigDecimal price) {
        List<TicketEntity> tickets = new ArrayList<>(rows * seatsInRow);
        for (int row = 1; row <= rows; row++) {
            for (int seat = 1; seat <= seatsInRow; seat++) {
                TicketEntity ticket = new TicketEntity();
                ticket.setConcert(concert);
                ticket.setSector(sector);
                ticket.setRowNumber(row);
                ticket.setSeatInRow(seat);
                ticket.setSeatNumber(sector + "-" + row + "-" + seat);
                ticket.setPrice(price);
                ticket.setStatus(TicketState.AVAILABLE);
                tickets.add(ticket);
            }
        }
        ticketRepository.saveAll(tickets);
    }
}
