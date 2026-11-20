package com.hakan.webproject.application.home;

import com.hakan.webproject.domain.enums.Roles;
import com.hakan.webproject.domain.models.Ticket;
import com.hakan.webproject.domain.transfer.TicketRequest;
import com.hakan.webproject.domain.transfer.TicketViewTransfer;
import com.hakan.webproject.repository.TicketRepo;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Transactional
@Service
@RequiredArgsConstructor
public class HomeService {
    private final TicketRepo _ticketRepo;

    public ServiceResult<List<TicketViewTransfer>> GetAllTickets(UUID accountId, Roles role){
        var isAdmin = role.equals(Roles.Admin);
        var tickets = isAdmin ? _ticketRepo.findAll() : _ticketRepo.findByCreatedById(accountId);
        List<TicketViewTransfer> ticketTransfers = new ArrayList<>();
        for (int i = 0; i < tickets.size(); i++) {
            var indexedTicket = tickets.get(i);
            ticketTransfers.add(new TicketViewTransfer(
                        indexedTicket.getNumber(),
                        indexedTicket.getTitle(),
                        indexedTicket.getDescription(),
                        indexedTicket.getStatus(),
                        indexedTicket.getPriority(),
                        indexedTicket.getCreatedAt(),
                        indexedTicket.getUpdatedAt(),
                        indexedTicket.getResolvedAt()));
        }
        return ServiceResult.ok(ticketTransfers,200);

    }
    public ServiceResult<List<TicketViewTransfer>> GetAssignedTickets(UUID accountId){
        var tickets = _ticketRepo.findByAssignedToId(accountId);
        List<TicketViewTransfer> ticketTransfers = new ArrayList<>();
        for (int i = 0; i < tickets.size(); i++) {
            var indexedTicket = tickets.get(i);
            ticketTransfers.add(new TicketViewTransfer(
                    indexedTicket.getNumber(),
                    indexedTicket.getTitle(),
                    indexedTicket.getDescription(),
                    indexedTicket.getStatus(),
                    indexedTicket.getPriority(),
                    indexedTicket.getCreatedAt(),
                    indexedTicket.getUpdatedAt(),
                    indexedTicket.getResolvedAt()));
        }
        return ServiceResult.ok(ticketTransfers,200);

    }

    public ServiceResult<Integer> CreateTicket(UUID accountId, TicketRequest ticketRequest){
        var generatedTicketNumber = generateTicketNumber();
        var ticket = new Ticket(
                generatedTicketNumber,
                ticketRequest.getTitle(),
                ticketRequest.getDescription(),
                accountId);
        _ticketRepo.save(ticket);
        return ServiceResult.ok(generatedTicketNumber,200);
    }
    private Integer generateTicketNumber() {
        Integer number;
        do {
            number = ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000);
        } while (_ticketRepo.existsByTicketNumber(number));
        return number;
    }

}
