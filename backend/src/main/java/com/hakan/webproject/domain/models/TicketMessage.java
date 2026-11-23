package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.BaseModel;
import com.hakan.webproject.domain.enums.TicketStatuses;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "TicketMessages")
@Getter
@Setter
public class TicketMessage extends BaseModel {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticketId", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "senderbyId", nullable = false)
    private Account sender;

    @Column(length = 500)
    private String content;

    public TicketMessage() {
    }

    public TicketMessage(Ticket ticket, Account sender, String content) {
        this.ticket = ticket;
        this.sender = sender;
        this.content = content;
    }

}
