package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.models.Account;
import com.hakan.webproject.domain.models.TicketMessage;
import com.hakan.webproject.domain.models.TicketStatusHistory;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
public class TicketTransferForAdmin {
    private TicketViewTransfer ticketViewTransfer;
    private List<TicketMessage> messages = new ArrayList<>();
    private List<TicketStatusHistory> statusHistory = new ArrayList<>();
    private Account createdBy;
    private Account assignedTo;

    public TicketTransferForAdmin(TicketViewTransfer ticketViewTransfer, List<TicketMessage> messages, List<TicketStatusHistory> statusHistory, Account createdBy, Account assignedTo) {
        this.ticketViewTransfer = ticketViewTransfer;
        this.messages = messages;
        this.statusHistory = statusHistory;
        this.createdBy = createdBy;
        this.assignedTo = assignedTo;
    }
}
