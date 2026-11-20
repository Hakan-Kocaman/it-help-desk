package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.models.TicketMessage;
import com.hakan.webproject.domain.models.TicketStatusHistory;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
public class TicketTransfer {
    private TicketViewTransfer ticketViewTransfer;
    private List<TicketMessage> messages = new ArrayList<>();
    private List<TicketStatusHistory> statusHistory = new ArrayList<>();

    public TicketTransfer(TicketViewTransfer ticketViewTransfer, List<TicketMessage> messages, List<TicketStatusHistory> statusHistory) {
        this.ticketViewTransfer = ticketViewTransfer;
        this.messages = messages;
        this.statusHistory = statusHistory;
    }
}
