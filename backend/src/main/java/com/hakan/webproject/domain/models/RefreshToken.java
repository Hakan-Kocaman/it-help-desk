package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.AccountOwned;
import com.hakan.webproject.domain.basemodels.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "RefreshTokens")
public class RefreshToken extends AccountOwned {
    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean revoked = false;

    protected RefreshToken() { }

    public RefreshToken(Account account, String token, Instant expiresAt) {
        this.setAccount(account);
        this.token = token;
        this.expiresAt = expiresAt;
    }
}
