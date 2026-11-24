package com.hakan.webproject.application.home;

import com.hakan.webproject.domain.enums.Roles;
import com.hakan.webproject.domain.transfer.TicketRequest;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.validation.Valid;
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

    //------------------Customer Endpoints-------------------------
    @GetMapping
    public ResponseEntity<Object> GetMyTickets(@AuthenticationPrincipal UUID accountId){
        var result = _homeService.GetMyTickets(accountId);
        return ServiceResult.toResponseEntity(result);
    }


    @PostMapping("/ticket")
    public ResponseEntity<Object> CreateTicket(@Valid @RequestBody TicketRequest ticketRequest, @AuthenticationPrincipal UUID accountId){
        var result = _homeService.CreateTicket(accountId, ticketRequest);
        return ServiceResult.toResponseEntity(result);
    }
    //------------------Customer Endpoints-------------------------

    //------------------Admin Endpoints-------------------------
    @GetMapping("/all")
    public ResponseEntity<Object> GetAllTickets(){
        var result = _homeService.GetAllTickets();
        return ServiceResult.toResponseEntity(result);

    }

    @GetMapping("/assigned")
    public ResponseEntity<Object> GetAssignedTickets(@AuthenticationPrincipal UUID accountId){
        var result = _homeService.GetAssignedTickets(accountId);
        return ServiceResult.toResponseEntity(result);

    }
    @GetMapping("/unassigned")
    public ResponseEntity<Object> GetUnassignedTickets(){
        var result = _homeService.GetUnassignedTickets();
        return ServiceResult.toResponseEntity(result);

    }
    //------------------Admin Endpoints-------------------------
}
