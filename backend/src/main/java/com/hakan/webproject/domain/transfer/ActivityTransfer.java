package com.hakan.webproject.domain.transfer;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ActivityTransfer {
    private int totalTickets;
    private Double averageRating;
    private List<TicketHistoryTransfer> lastStatusChanges;

    public ActivityTransfer(int totalTickets, Double averageRating, List<TicketHistoryTransfer> lastStatusChanges) {
        this.totalTickets = totalTickets;
        this.averageRating = averageRating;
        this.lastStatusChanges = lastStatusChanges;
    }
}
