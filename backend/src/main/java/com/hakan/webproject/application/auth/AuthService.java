package com.hakan.webproject.application.auth;

import com.hakan.webproject.domain.enums.Roles;
import com.hakan.webproject.domain.mapper.Mappers;
import com.hakan.webproject.domain.models.Account;
import com.hakan.webproject.domain.models.LoginAttempt;
import com.hakan.webproject.domain.models.RefreshToken;
import com.hakan.webproject.domain.transfer.AccountTransfer;
import com.hakan.webproject.domain.transfer.LoginRequest;
import com.hakan.webproject.domain.transfer.RegisterRequest;
import com.hakan.webproject.infrastructure.token.JwtService;
import com.hakan.webproject.repository.AuthRepo;
import com.hakan.webproject.repository.LoginAttemptRepo;
import com.hakan.webproject.repository.RefreshTokenRepo;
import com.hakan.webproject.tool.HashService;
import com.hakan.webproject.tool.RegexPatterns;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Transactional
@Service
@RequiredArgsConstructor
public class AuthService {
    private final HashService _hashService;
    private final AuthRepo _authRepo;
    private final JwtService _jwtService;
    private final RefreshTokenRepo _refreshTokenRepo;
    private final LoginAttemptRepo _loginAttemptRepo;
    private static final int MAX_FAILED_ATTEMPTS = 10;
    private static final Duration ATTEMPT_WINDOW = Duration.ofHours(24);

    // Brute force attack protection | 10 incorrect attempts allowed for last 24 hours
    private boolean isLockedOut(UUID accountId) {
        Instant since = Instant.now().minus(ATTEMPT_WINDOW);

        Instant lastSuccess = _loginAttemptRepo
                .findFirstByAccountIdAndSuccessTrueOrderByCreatedAtDesc(accountId)
                .map(LoginAttempt::getCreatedAt)
                .orElse(null);

        if (lastSuccess != null && lastSuccess.isAfter(since))
            since = lastSuccess;

        long failures = _loginAttemptRepo
                .countByAccountIdAndSuccessFalseAndCreatedAtAfter(accountId, since);

        return failures >= MAX_FAILED_ATTEMPTS;
    }


    public ServiceResult<AccountTransfer> GetAuth(UUID accountId) {
        Account account = _authRepo.findById(accountId).orElse(null);
        if (account == null)
            return ServiceResult.fail("Account not found.", 404);

        return ServiceResult.ok(Mappers.MapAccountToTransfer(account), 200);
    }

    public ServiceResult<String> Register(RegisterRequest registerRequest){
        var normalizedUsername = registerRequest.getUsername().trim();
        if (!normalizedUsername.matches(RegexPatterns.USERNAME)){
            return ServiceResult.fail("Username format is invalid.", 400);
        }
        var normalizedPassword = registerRequest.getPassword().trim();
        if (!normalizedPassword.matches(RegexPatterns.PASSWORD)){
            return ServiceResult.fail("Password format is invalid.", 400);
        }
        var usernameHolding = _authRepo.existsByUsername(normalizedUsername);
        if (usernameHolding){
            return ServiceResult.fail("Username exists.", 409);
        }
        var newAccount = new Account(
                normalizedUsername,
                _hashService.hash(normalizedPassword),
                Roles.Customer
                );
        _authRepo.save(newAccount);
        return ServiceResult.ok("Account created",200);
    }

    public ServiceResult<Void> Login(LoginRequest loginRequest, HttpServletResponse response){
        var normalizedPassword = loginRequest.getPassword().trim();
        if (!normalizedPassword.matches(RegexPatterns.PASSWORD)){
            return ServiceResult.fail("Password format is invalid.", 400);
        }
        var normalizedUsername = (loginRequest.getUsername()).trim();
        if (!normalizedUsername.matches(RegexPatterns.USERNAME)){
            return ServiceResult.fail("Username format is invalid.", 400);
        }

        Account account = _authRepo.findByUsername(normalizedUsername).orElse(null);

        var passwordCorrect = account != null && _hashService.hash(normalizedPassword).equals(account.getPasswordHash());

        boolean tooManyIncorrectAttempt = account!=null && isLockedOut(account.getId());
        if (tooManyIncorrectAttempt){
            return ServiceResult.fail("Too many incorrect attemps",429);
        }

        if (account == null){
            return ServiceResult.fail("Incorrect username or password",400);
        }
        if (!passwordCorrect){
            _loginAttemptRepo.save(new LoginAttempt(account, false));
            return ServiceResult.fail("Incorrect username or password",400);
        }

        _loginAttemptRepo.save(new LoginAttempt(account, true));
        // give token
        _jwtService.issueTokens(account, response);
        return ServiceResult.ok(null,200);
    }
    @Transactional
    public ServiceResult<Void> Logout(String refreshToken, HttpServletResponse response) {
        _jwtService.revokeRefreshToken(refreshToken);
        _jwtService.clearTokens(response);
        return ServiceResult.ok(null, 204);
    }

    @Transactional
    public ServiceResult<Void> Refresh(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank())
            return ServiceResult.fail("Refresh token is missing.", 401);

        RefreshToken stored = _refreshTokenRepo.findByToken(refreshToken).orElse(null);
        if (stored == null || stored.isRevoked() || stored.isExpired()) {
            _jwtService.clearTokens(response);
            return ServiceResult.fail("Invalid refresh token.", 401);
        }

        Account account = stored.getAccount();

        stored.setRevoked(true);                  // rotation: eski token tek kullanımlık
        _jwtService.issueTokens(account, response);
        return ServiceResult.ok(null, 200);
    }

}

