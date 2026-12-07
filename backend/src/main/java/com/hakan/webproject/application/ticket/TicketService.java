package com.hakan.webproject.application.ticket;

import com.hakan.webproject.domain.enums.TicketStatuses;
import com.hakan.webproject.domain.mapper.Mappers;
import com.hakan.webproject.domain.models.SatisfactionRating;
import com.hakan.webproject.domain.models.TicketMessage;
import com.hakan.webproject.domain.models.TicketStatusHistory;
import com.hakan.webproject.domain.transfer.*;
import com.hakan.webproject.repository.*;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.hakan.webproject.domain.mapper.Mappers.MapRatingToTransfer;
import static com.hakan.webproject.domain.mapper.Mappers.MapTicketHistoryListToTransfer;

@Transactional
@Service
@RequiredArgsConstructor
public class TicketService {
    private final AuthRepo _authRepo;
    private final TicketRepo _ticketRepo;
    private final TicketMessageRepo _ticketMessageRepo;
    private final TicketStatusHistoryRepo _ticketStatusHistoryRepo;
    private final SatisfactionRatingRepo _satisfactionRatingRepo;




    //------------------Shared Services-------------------------
    public ServiceResult<TicketTransfer> GetTicket(Integer ticketNumber, UUID accountId, boolean isAdmin){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (!(ticket.getCreatedBy().getId().equals(accountId) || isAdmin)){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        var ticketMessages = _ticketMessageRepo.findByTicketOrderByCreatedAtDesc(ticket);

        var ticketTransfer = new TicketTransfer(Mappers.MapTicketToViewTransfer(ticket), Mappers.MapMessageListToTransfer(ticketMessages));
        return ServiceResult.ok(ticketTransfer,200);
    }

    public ServiceResult<Void> Message(Integer ticketNumber, UUID accountId, String content){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        var isReviewer = ticket.getAssignedTo() != null && ticket.getAssignedTo().getId().equals(accountId);
        var isCreater = ticket.getCreatedBy().getId().equals(accountId);
        if (!(isCreater || isReviewer)){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        if (ticket.getStatus() == TicketStatuses.Closed){
            return ServiceResult.fail("Ticket closed",410);
        }
        var sender = _authRepo.findById(accountId).orElse(null);
        if (sender == null){
            return ServiceResult.fail("Session invalid", 401);
        }
        var ticketMessage = new TicketMessage(ticket, sender, content);
        _ticketMessageRepo.save(ticketMessage);
        return ServiceResult.ok(null,204);
    }
    //------------------Shared Services-------------------------

    //------------------Customer Services-------------------------
    public ServiceResult<Void> EditTicket(Integer ticketNumber, UUID accountId, TicketRequest ticketRequest){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (!(ticket.getCreatedBy().getId().equals(accountId))){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        if (!ticket.getStatus().equals(TicketStatuses.Open)){
            return ServiceResult.fail("Ticket not editable",400);
        }
        ticket.setDescription(ticketRequest.getDescription());
        ticket.setTitle(ticketRequest.getTitle());
        ticket.setCategory(ticketRequest.getCategory());
        ticket.setPriority(ticketRequest.getPriority());
        return ServiceResult.ok(null, 200);
    }
    public ServiceResult<Void> DeleteTicket(Integer ticketNumber, UUID accountId){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (!(ticket.getCreatedBy().getId().equals(accountId))){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        if (!ticket.getStatus().equals(TicketStatuses.Open)){
            return ServiceResult.fail("Ticket not deletable",400);
        }
        _ticketRepo.delete(ticket);
        return ServiceResult.ok(null, 200);
    }
    public ServiceResult<Void> RateTicket(Integer ticketNumber, UUID accountId, RatingTransfer ratingTransfer){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (!(ticket.getCreatedBy().getId().equals(accountId))){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        if (!ticket.getStatus().equals(TicketStatuses.Closed)){
            return ServiceResult.fail("Ticket not rateable",400);
        }
        var ratingExists = _satisfactionRatingRepo.existsByTicket(ticket);
        if (ratingExists){
            return ServiceResult.fail("Ticket has been rated before.",409);
        }
        _satisfactionRatingRepo.save(new SatisfactionRating(ticket, ratingTransfer.getScore(), ratingTransfer.getComment()));
        return ServiceResult.ok(null, 200);
    }
    public ServiceResult<RatingTransfer> GetRating(Integer ticketNumber, UUID accountId){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (!(ticket.getCreatedBy().getId().equals(accountId))){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        var rating = _satisfactionRatingRepo.findByTicket(ticket).orElse(null);
        if (rating == null){
            return ServiceResult.fail("Ticket not rated",404);
        }
        return ServiceResult.ok(MapRatingToTransfer(rating),200);
    }
    //------------------Customer Services-------------------------

    //------------------Admin Services-------------------------
    public ServiceResult<Void> AssignTicket(Integer ticketNumber, UUID accountId){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (ticket.getAssignedTo() != null){
            return ServiceResult.fail("Ticket assigned to someone.",403);
        }
        var admin = _authRepo.findById(accountId).orElse(null);
        if (admin == null){
            return ServiceResult.fail("Session invalid",401);
        }
        ticket.setAssignedTo(admin);
        var ticketStatusRecord = new TicketStatusHistory(ticket, TicketStatuses.Open,TicketStatuses.InProgress, admin,"");
        _ticketStatusHistoryRepo.save(ticketStatusRecord);
        ticket.setStatus(TicketStatuses.InProgress);
        return ServiceResult.ok(null,200);
    }
    public ServiceResult<Void> ChangeStatus(Integer ticketNumber, UUID accountId, TicketStatuses ticketStatus){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (ticket.getAssignedTo() == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (!(ticket.getAssignedTo().getId().equals(accountId))){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        if (ticketStatus.equals(TicketStatuses.Open) || ticket.getStatus().equals(TicketStatuses.Closed)){
            return ServiceResult.fail("Bad request",400);
        }
        var admin = _authRepo.findById(accountId).orElse(null);
        if (admin == null){
            return ServiceResult.fail("Session invalid",401);
        }
        if (ticketStatus.equals(TicketStatuses.Closed)){
            ticket.setClosedAt(Instant.now());
        }
        var ticketStatusRecord = new TicketStatusHistory(ticket, ticket.getStatus(),ticketStatus, admin,"");
        _ticketStatusHistoryRepo.save(ticketStatusRecord);
        ticket.setStatus(ticketStatus);
        return ServiceResult.ok(null,200);
    }
    public ServiceResult<List<TicketHistoryTransfer>> GetTicketHistory(Integer ticketNumber, UUID accountId){
        var ticket = _ticketRepo.getTicketByNumber(ticketNumber);
        if (ticket == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (ticket.getAssignedTo() == null){
            return ServiceResult.fail("Ticket not found.",404);
        }
        if (!(ticket.getAssignedTo().getId().equals(accountId))){
            return ServiceResult.fail("Ticket not found.",404); // not giving existence info
        }
        var statusHistory = _ticketStatusHistoryRepo.findAllByTicketOrderByCreatedAtDesc(ticket);
        return ServiceResult.ok(MapTicketHistoryListToTransfer(statusHistory),200);
    }
    //------------------Admin Services-------------------------

}
