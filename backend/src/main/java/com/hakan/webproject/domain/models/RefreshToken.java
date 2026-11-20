package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.AccountOwned;
import com.hakan.webproject.domain.basemodels.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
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
        super(account);
        this.token = token;
        this.expiresAt = expiresAt;
    }
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
