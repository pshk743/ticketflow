package com.ticketflow.ticket.api.client;

import com.ticketflow.ticket.api.dto.request.ReserveTicketRequest;
import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "ticket-server", url = "${feign.ticket.url:http://localhost:8081}")
public interface TicketClient {

    @GetMapping("/api/tickets/{id}")
    TicketResponse getTicket(@PathVariable("id") Long id);

    @PostMapping("/api/tickets/{id}/reserve")
    ReservationResponse reserveTicket(@PathVariable("id") Long ticketId,
                                      @RequestBody ReserveTicketRequest request);

    @PostMapping("/api/tickets/{id}/pay")
    ReservationResponse payForTicket(@PathVariable("id") Long ticketId);

    @PostMapping("/api/tickets/{id}/cancel")
    void cancelReservation(@PathVariable("id") Long ticketId);
}
