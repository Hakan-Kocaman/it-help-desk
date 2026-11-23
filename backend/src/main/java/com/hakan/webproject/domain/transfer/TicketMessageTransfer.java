package com.hakan.webproject.domain.transfer;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class TicketMessageTransfer {
    private String senderName;
    private String content;
    private Instant createdAt;

    public TicketMessageTransfer(String senderName, String content, Instant createdAt) {
        this.senderName = senderName;
        this.content = content;
        this.createdAt = createdAt;
    }
}
