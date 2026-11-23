package com.hakan.webproject.application.home;

import com.hakan.webproject.domain.enums.Roles;
import com.hakan.webproject.domain.enums.TicketStatuses;
import com.hakan.webproject.domain.models.Ticket;
import com.hakan.webproject.domain.transfer.TicketRequest;
import com.hakan.webproject.domain.transfer.TicketViewTransfer;
import com.hakan.webproject.repository.AuthRepo;
import com.hakan.webproject.repository.TicketRepo;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    //------------------Customer Services-------------------------
    public ServiceResult<List<TicketViewTransfer>> GetMyTickets(UUID accountId){
        var tickets = _ticketRepo.findByCreatedById(accountId);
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
        var tickets = _ticketRepo.findAll();
        return ServiceResult.ok(MapTicketListToTransfer(tickets),200);
    }
    public ServiceResult<List<TicketViewTransfer>> GetAssignedTickets(UUID accountId){
        var tickets = _ticketRepo.findByAssignedToId(accountId);
        for (int i = 0; i < tickets.size() ; i++) {
            if (tickets.get(i).getStatus()==TicketStatuses.Closed){
                tickets.remove(tickets.get(i));
            }
        }
        return ServiceResult.ok(MapTicketListToTransfer(tickets),200);
    }
    public ServiceResult<List<TicketViewTransfer>> GetUnassignedTickets(){
        var tickets = _ticketRepo.findByStatus((TicketStatuses.Open));
        return ServiceResult.ok(MapTicketListToTransfer(tickets),200);
    }
    //------------------Admin Services-------------------------




}
