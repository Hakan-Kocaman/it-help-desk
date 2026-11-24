package com.hakan.webproject.application.home;

import com.hakan.webproject.domain.enums.TicketStatuses;
import com.hakan.webproject.domain.models.Ticket;
import com.hakan.webproject.domain.transfer.TicketRequest;
import com.hakan.webproject.domain.transfer.TicketViewTransfer;
import com.hakan.webproject.infrastructure.notification.NotificationService;
import com.hakan.webproject.repository.AuthRepo;
import com.hakan.webproject.repository.TicketRepo;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static com.hakan.webproject.domain.mapper.Mappers.MapTicketListToTransfer;

@Transactional
@Service
@RequiredArgsConstructor
public class HomeService {
    private final TicketRepo _ticketRepo;
    private final AuthRepo _authRepo;
    private final NotificationService _notificationService;

    //------------------Customer Services-------------------------
    public ServiceResult<List<TicketViewTransfer>> GetMyTickets(UUID accountId){
        var tickets = _ticketRepo.findByCreatedByIdOrderByCreatedAtDesc(accountId);
        return ServiceResult.ok(MapTicketListToTransfer(tickets),200);
    }
    public ServiceResult<Integer> CreateTicket(UUID accountId, TicketRequest ticketRequest){
        var generatedTicketNumber = generateTicketNumber();
        var account = _authRepo.findById(accountId).orElse(null);
        if (account == null){
            return ServiceResult.fail("Session invalid",401);
        }
        var ticket = new Ticket(
                generatedTicketNumber,
                ticketRequest.getTitle(),
                ticketRequest.getDescription(),
                TicketStatuses.Open,
                ticketRequest.getPriority(),
                ticketRequest.getCategory(),
                account);
        _ticketRepo.save(ticket);
        _notificationService.notify(ticket);
        return ServiceResult.ok(generatedTicketNumber,200);
    }
    private Integer generateTicketNumber() {
        Integer number;
        do {
            number = ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000);
        } while (_ticketRepo.existsByNumber(number));
        return number;
    }
    //------------------Customer Services-------------------------

    //------------------Admin Services-------------------------

    public ServiceResult<List<TicketViewTransfer>> GetAllTickets(){
        var tickets = _ticketRepo.findAllByOrderByCreatedAtDesc();
        return ServiceResult.ok(MapTicketListToTransfer(tickets),200);
    }
    public ServiceResult<List<TicketViewTransfer>> GetAssignedTickets(UUID accountId){
        var tickets = _ticketRepo.findByAssignedToIdAndStatusNotOrderByCreatedAtDesc(accountId,TicketStatuses.Closed);
        return ServiceResult.ok(MapTicketListToTransfer(tickets),200);
    }
    public ServiceResult<List<TicketViewTransfer>> GetUnassignedTickets(){
        var tickets = _ticketRepo.findByStatusOrderByCreatedAtDesc((TicketStatuses.Open));
        return ServiceResult.ok(MapTicketListToTransfer(tickets),200);
    }
    //------------------Admin Services-------------------------




}
