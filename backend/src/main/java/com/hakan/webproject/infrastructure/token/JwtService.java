package com.hakan.webproject.infrastructure.token;

import com.hakan.webproject.domain.models.Account;
import com.hakan.webproject.domain.models.RefreshToken;
import com.hakan.webproject.repository.RefreshTokenRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    public static final String ACCESS_COOKIE = "accessToken";
    public static final String REFRESH_COOKIE = "refreshToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SecretKey key;
    private final long accessExpirationMs;
    private final int refreshDays;
    private final boolean secureCookie;
    private final RefreshTokenRepo refreshTokenRepo;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.access-expiration-ms}") long accessExpirationMs,
                      @Value("${jwt.refresh-expiration-days}") int refreshDays,
                      @Value("${jwt.secure-cookie:false}") boolean secureCookie,
                      RefreshTokenRepo refreshTokenRepo) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshDays = refreshDays;
        this.secureCookie = secureCookie;
        this.refreshTokenRepo = refreshTokenRepo;
    }

    // ===================== Access token (JWT) =====================

    public String generateAccessToken(Account account) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(account.getId().toString())
                .claim("role", account.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(accessExpirationMs)))
                .signWith(key)
                .compact();
    }

    // İmza bozuksa ya da süresi dolmuşsa JwtException fırlatır
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ===================== Refresh token (DB) =====================

    public String createRefreshToken(Account account) {
        byte[] bytes = new byte[64];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokenRepo.save(new RefreshToken(
                account, token, Instant.now().plus(refreshDays, ChronoUnit.DAYS)));
        return token;
    }

    @Transactional
    public void revokeRefreshToken(String token) {
        if (token == null || token.isBlank()) return;
        var refreshToken = refreshTokenRepo.findByToken(token).orElse(null);
        if (refreshToken == null){
            return;
        }
        refreshToken.setRevoked(true);
    }

    // ===================== Cookie =====================

    // Login ve refresh'te ikisini birden üretip cookie'ye yazar
    public void issueTokens(Account account, HttpServletResponse response) {
        setCookie(response, ACCESS_COOKIE, generateAccessToken(account),
                "/", Duration.ofMillis(accessExpirationMs));
        setCookie(response, REFRESH_COOKIE, createRefreshToken(account),
                "/", Duration.ofDays(refreshDays));
    }

    // Logout'ta ve geçersiz refresh'te ikisini birden siler
    public void clearTokens(HttpServletResponse response) {
        setCookie(response, ACCESS_COOKIE, "", "/", Duration.ZERO);
        setCookie(response, REFRESH_COOKIE, "", "/", Duration.ZERO);
    }

    // Filter'ın access token'ı okuması için
    public String readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (Cookie c : request.getCookies()) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }

    private void setCookie(HttpServletResponse response, String name, String value,
                           String path, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path(path)
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}