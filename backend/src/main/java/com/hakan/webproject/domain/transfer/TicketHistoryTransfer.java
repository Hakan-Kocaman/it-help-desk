package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.enums.TicketStatuses;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class TicketHistoryTransfer {
    private Integer ticketNumber;
    private String changedBy;
    private TicketStatuses oldStatus;
    private TicketStatuses newStatus;
    private Instant createdAt;

    public TicketHistoryTransfer(Integer ticketNumber, String changedBy, TicketStatuses oldStatus, TicketStatuses newStatus, Instant createdAt) {
        this.ticketNumber = ticketNumber;
        this.changedBy = changedBy;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.createdAt = createdAt;
    }
}
