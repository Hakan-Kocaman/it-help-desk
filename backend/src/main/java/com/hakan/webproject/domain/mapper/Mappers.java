package com.hakan.webproject.domain.mapper;

import com.hakan.webproject.domain.models.Ticket;
import com.hakan.webproject.domain.models.TicketMessage;
import com.hakan.webproject.domain.models.TicketStatusHistory;
import com.hakan.webproject.domain.transfer.TicketHistoryTransfer;
import com.hakan.webproject.domain.transfer.TicketMessageTransfer;
import com.hakan.webproject.domain.transfer.TicketViewTransfer;

import java.util.ArrayList;
import java.util.List;

public class Mappers {
    public static List<TicketHistoryTransfer> MapTicketHistoryListToTransfer(List<TicketStatusHistory> ticketStatusHistories){
        List<TicketHistoryTransfer> ticketHistoryTransfers = new ArrayList<>();
        for (int i = 0; i < ticketStatusHistories.size(); i++) {
            var indexedTicketHistory = ticketStatusHistories.get(i);
            ticketHistoryTransfers.add(new TicketHistoryTransfer(
                    indexedTicketHistory.getOldStatus(),
                    indexedTicketHistory.getNewStatus(),
                    indexedTicketHistory.getCreatedAt()));
        }
        return ticketHistoryTransfers;
    }
    public static List<TicketViewTransfer> MapTicketListToTransfer(List<Ticket> tickets){
        List<TicketViewTransfer> ticketTransfers = new ArrayList<>();
        for (int i = 0; i < tickets.size(); i++) {
            var indexedTicket = tickets.get(i);
            ticketTransfers.add(new TicketViewTransfer(
                    indexedTicket.getNumber(),
                    indexedTicket.getTitle(),
                    indexedTicket.getDescription(),
                    indexedTicket.getCategory(),
                    indexedTicket.getStatus(),
                    indexedTicket.getPriority(),
                    indexedTicket.getCreatedAt(),
                    indexedTicket.getUpdatedAt(),
                    indexedTicket.getResolvedAt()));
        }
        return ticketTransfers;
    }
    public static TicketViewTransfer MapTicketToViewTransfer(Ticket ticket){
        return new TicketViewTransfer(
                ticket.getNumber(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getResolvedAt());
    }
    public TicketMessageTransfer MapMessageToTransfer(TicketMessage ticketMessage){
        return new TicketMessageTransfer(ticketMessage.getSender().getUsername(), ticketMessage.getContent(), ticketMessage.getCreatedAt());
    }
}
