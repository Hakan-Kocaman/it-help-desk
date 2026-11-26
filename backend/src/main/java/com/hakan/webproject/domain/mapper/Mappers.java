package com.hakan.webproject.domain.mapper;

import com.hakan.webproject.domain.models.Account;
import com.hakan.webproject.domain.models.Ticket;
import com.hakan.webproject.domain.models.TicketMessage;
import com.hakan.webproject.domain.models.TicketStatusHistory;
import com.hakan.webproject.domain.transfer.AccountTransfer;
import com.hakan.webproject.domain.transfer.TicketHistoryTransfer;
import com.hakan.webproject.domain.transfer.TicketMessageTransfer;
import com.hakan.webproject.domain.transfer.TicketViewTransfer;

import java.util.ArrayList;
import java.util.List;

public class Mappers {
    public static AccountTransfer MapAccountToTransfer(Account account){
        return new AccountTransfer(account.getUsername(), account.getRole());
    }

    public static List<TicketHistoryTransfer> MapTicketHistoryListToTransfer(List<TicketStatusHistory> ticketStatusHistories){
        List<TicketHistoryTransfer> ticketHistoryTransfers = new ArrayList<>();
        for (int i = 0; i < ticketStatusHistories.size(); i++) {
            var indexedTicketHistory = ticketStatusHistories.get(i);
            ticketHistoryTransfers.add(new TicketHistoryTransfer(
                    indexedTicketHistory.getTicket().getNumber(),
                    indexedTicketHistory.getChangedBy().getUsername(),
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
                    indexedTicket.getClosedAt()));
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
                ticket.getClosedAt());
    }
    public TicketMessageTransfer MapMessageToTransfer(TicketMessage ticketMessage){
        return new TicketMessageTransfer(ticketMessage.getSender().getUsername(), ticketMessage.getContent(), ticketMessage.getCreatedAt());
    }

    public static List<TicketMessageTransfer> MapMessageListToTransfer(List<TicketMessage> ticketMessages){
        List<TicketMessageTransfer> messageTransfers = new ArrayList<>();
        for (int i = 0; i < ticketMessages.size(); i++) {
            var indexedTicket = ticketMessages.get(i);
            messageTransfers.add(new TicketMessageTransfer(
                    indexedTicket.getSender().getUsername(),
                    indexedTicket.getContent(),
                    indexedTicket.getCreatedAt()));
        }
        return messageTransfers;
    }
}
