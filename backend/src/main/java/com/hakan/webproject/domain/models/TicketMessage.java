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

    // Ticket ilk açıldığında null
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TicketStatuses oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatuses newStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changedById", nullable = false)
    private Account changedBy;

    @Column(length = 500)
    private String note;

    public TicketMessage() {
    }

    public TicketMessage(Ticket ticket, TicketStatuses oldStatus, TicketStatuses newStatus, Account changedBy, String note) {
        this.ticket = ticket;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.note = note;
    }
}
