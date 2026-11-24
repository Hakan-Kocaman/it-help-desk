package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.enums.Roles;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AccountTransfer {
    private String username;
    private Roles role = Roles.Customer;

    public AccountTransfer(String username, Roles role) {
        this.username = username;
        this.role = role;
    }
}
