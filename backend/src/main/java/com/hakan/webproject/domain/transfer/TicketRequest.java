package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.enums.TicketCategories;
import com.hakan.webproject.domain.enums.TicketPriorities;
import lombok.Getter;

@Getter
public class TicketRequest {
    private String title;
    private String description;
    private TicketCategories category;
    private TicketPriorities priority;
}
