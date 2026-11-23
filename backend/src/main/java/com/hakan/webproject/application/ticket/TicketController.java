package com.hakan.webproject.application.ticket;

import com.hakan.webproject.domain.enums.Roles;
import com.hakan.webproject.domain.enums.TicketStatuses;
import com.hakan.webproject.domain.transfer.RatingRequest;
import com.hakan.webproject.domain.transfer.TicketRequest;
import com.hakan.webproject.tool.ServiceResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/ticket/{ticketNumber}")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService _ticketService;

    //------------------Shared Endpoints-------------------------
    @GetMapping
    public ResponseEntity<Object> GetTicket(@PathVariable Integer ticketNumber, @AuthenticationPrincipal UUID accountId, @AuthenticationPrincipal Roles role){
        var result = _ticketService.GetTicket(ticketNumber, accountId, role);
        return ServiceResult.toResponseEntity(result);
    }

    @PostMapping("/message")
    public ResponseEntity<Object> PostMessage(@PathVariable Integer ticketNumber,@AuthenticationPrincipal UUID accountId,  @RequestBody String content){
        var result = _ticketService.Message(ticketNumber, accountId, content);
        return ServiceResult.toResponseEntity(result);
    }
    //------------------Shared Endpoints-------------------------


    //------------------Customer Endpoints-------------------------
    @PutMapping
    public ResponseEntity<Object> EditTicket(@PathVariable Integer ticketNumber, @AuthenticationPrincipal UUID accountId, @RequestBody TicketRequest ticketRequest){
        var result = _ticketService.EditTicket(ticketNumber,accountId, ticketRequest);
        return ServiceResult.toResponseEntity(result);
    }
    @DeleteMapping
    public ResponseEntity<Object> DeleteTicket(@PathVariable Integer ticketNumber, @AuthenticationPrincipal UUID accountId){
        var result = _ticketService.DeleteTicket(ticketNumber, accountId);
        return ServiceResult.toResponseEntity(result);
    }
    @PostMapping("/rate")
    public ResponseEntity<Object> RateTicket(@PathVariable Integer ticketNumber, @AuthenticationPrincipal UUID accountId, @RequestBody RatingRequest ratingRequest){
        var result = _ticketService.RateTicket(ticketNumber,accountId,ratingRequest);
        return ServiceResult.toResponseEntity(result);
    }
    //------------------Customer Endpoints-------------------------


    //------------------Admin Endpoints-------------------------
    @PatchMapping("/assign")
    public ResponseEntity<Object> AssignTicket(@PathVariable Integer ticketNumber, @AuthenticationPrincipal UUID accountId){
        var result = _ticketService.AssignTicket(ticketNumber,accountId);
        return ServiceResult.toResponseEntity(result);
    }
    @PatchMapping("/status")
    public ResponseEntity<Object> ChangeTicketStatus(@PathVariable Integer ticketNumber, @AuthenticationPrincipal UUID accountId, @RequestBody TicketStatuses ticketStatus){
        var result = _ticketService.ChangeStatus(ticketNumber,accountId,ticketStatus);
        return ServiceResult.toResponseEntity(result);
    }
    @GetMapping("/history")
    public ResponseEntity<Object> GetTicketHistory(@PathVariable Integer ticketNumber, @AuthenticationPrincipal UUID accountId){
        var result = _ticketService.GetTicketHistory(ticketNumber,accountId);
        return ServiceResult.toResponseEntity(result);
    }
    //------------------Admin Endpoints-------------------------

}
