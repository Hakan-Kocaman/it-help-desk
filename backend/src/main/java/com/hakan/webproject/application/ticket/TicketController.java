package com.hakan.webproject.application.ticket;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ticket")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService _ticketService;

    @GetMapping
    public void GetAllTickets(){

    }
    @GetMapping("/{ticketNumber}")
    public void GetTicket(@PathVariable Integer ticketNumber){

    }
    @PostMapping
    public void CreateTicket(){

    }
    @PutMapping("/{ticketNumber}")
    public void EditTicket(@PathVariable Integer ticketNumber){

    }
    @DeleteMapping("/{ticketNumber}")
    public void DeleteTicket(@PathVariable Integer ticketNumber){

    }
    @PostMapping("/{ticketNumber}/message")
    public void PostMessage(@PathVariable Integer ticketNumber){

    }
    @PostMapping("/{ticketNumber}/rate")
    public void RateTicket(@PathVariable Integer ticketNumber){

    }

    // Admin
    @PatchMapping("/{ticketNumber}/assign")
    public void AssignTicket(@PathVariable Integer ticketNumber){

    }
    @PatchMapping("/{ticketNumber}/status")
    public void ChangeTicketStatus(@PathVariable Integer ticketNumber){

    }
    @GetMapping("/{ticketNumber}/history")
    public void GetTicketHistory(@PathVariable Integer ticketNumber){

    }

}
