package com.hakan.webproject.application.auth;

import com.hakan.webproject.domain.transfer.LoginRequest;
import com.hakan.webproject.domain.transfer.RegisterRequest;
import com.hakan.webproject.infrastructure.token.JwtService;
import com.hakan.webproject.tool.ServiceResult;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService _authService;

    // Protected
    @GetMapping
    public ResponseEntity<Object> GetAuth(@AuthenticationPrincipal UUID accountId){
        var result = _authService.GetAuth(accountId);
        return ServiceResult.toResponseEntity(result);
    }

    @PostMapping("/login")
    public ResponseEntity<Object> Login(@RequestBody @Valid LoginRequest loginRequest, HttpServletResponse response){
        var result = _authService.Login(loginRequest, response);
        return ServiceResult.toResponseEntity(result);
    }
    @PostMapping("/register")
    public ResponseEntity<Object> Register(@RequestBody @Valid RegisterRequest registerRequest){
        var result = _authService.Register(registerRequest);
        return ServiceResult.toResponseEntity(result);
    }
    // Protected
    @PostMapping("/logout")
    public ResponseEntity<Object> Logout(@CookieValue(name = JwtService.REFRESH_COOKIE, required = true) String refreshToken, HttpServletResponse response){
        var result = _authService.Logout(refreshToken, response);
        return ServiceResult.toResponseEntity(result);
    }
    @PostMapping("/refresh")
    public ResponseEntity<Object> Refresh(@CookieValue(name = JwtService.REFRESH_COOKIE, required = false) String refreshToken, HttpServletResponse response){
        var result = _authService.Refresh(refreshToken, response);
        return ServiceResult.toResponseEntity(result);
    }
}
