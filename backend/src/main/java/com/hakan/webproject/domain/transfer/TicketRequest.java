package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.enums.TicketCategories;
import com.hakan.webproject.domain.enums.TicketPriorities;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TicketRequest {

    @NotBlank
    @Size(max = 100)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @NotNull
    private TicketCategories category;

    @NotNull
    private TicketPriorities priority;
}
