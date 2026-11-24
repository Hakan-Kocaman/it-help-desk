package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.models.TicketMessage;
import com.hakan.webproject.domain.models.TicketStatusHistory;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class TicketTransfer {
    private TicketViewTransfer ticketViewTransfer;
    private List<TicketMessageTransfer> messages = new ArrayList<>();

    public TicketTransfer(TicketViewTransfer ticketViewTransfer, List<TicketMessageTransfer> messages) {
        this.ticketViewTransfer = ticketViewTransfer;
        this.messages = messages;
    }
}
