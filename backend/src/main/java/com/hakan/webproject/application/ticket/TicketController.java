package com.hakan.webproject.application.ticket;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ticket/{ticketNumber}")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService _ticketService;

    @GetMapping
    public void GetTicket(@PathVariable Integer ticketNumber){

    }
    @PutMapping
    public void EditTicket(@PathVariable Integer ticketNumber){

    }
    @DeleteMapping
    public void DeleteTicket(@PathVariable Integer ticketNumber){

    }
    @PostMapping("/message")
    public void PostMessage(@PathVariable Integer ticketNumber){

    }
    @PostMapping("/rate")
    public void RateTicket(@PathVariable Integer ticketNumber){

    }

    // Admin
    @PatchMapping("/assign")
    public void AssignTicket(@PathVariable Integer ticketNumber){

    }
    @PatchMapping("/status")
    public void ChangeTicketStatus(@PathVariable Integer ticketNumber){

    }
    @GetMapping("/history")
    public void GetTicketHistory(@PathVariable Integer ticketNumber){

    }

}
