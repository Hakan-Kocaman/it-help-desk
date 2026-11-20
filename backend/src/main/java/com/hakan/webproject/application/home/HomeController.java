package com.hakan.webproject.application.home;

import com.hakan.webproject.domain.enums.Roles;
import com.hakan.webproject.domain.transfer.TicketRequest;
import com.hakan.webproject.tool.ServiceResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {
    private final HomeService _homeService;

    // Shared
    @GetMapping
    public ResponseEntity<Object> GetAllTickets(@AuthenticationPrincipal UUID accountId, @AuthenticationPrincipal Roles role){
        var result = _homeService.GetAllTickets(accountId, role);
        return ServiceResult.toResponseEntity(result);
    }

    // Customer
    @PostMapping("/ticket")
    public ResponseEntity<Object> CreateTicket(@RequestBody TicketRequest ticketRequest, @AuthenticationPrincipal UUID accountId){
        var result = _homeService.CreateTicket(ticketRequest, accountId);
        return ServiceResult.toResponseEntity(result);
    }

    // Admin
    @GetMapping("/assigned")
    public ResponseEntity<Object> GetAllTickets(@AuthenticationPrincipal UUID accountId){
        var result = _homeService.GetAssignedTickets(accountId);
        return ServiceResult.toResponseEntity(result);

    }
}
