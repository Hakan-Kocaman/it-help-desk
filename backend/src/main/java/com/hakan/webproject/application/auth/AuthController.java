package com.hakan.webproject.application.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService _authService;

    @GetMapping
    public void GetAuth(){

    }

    @PostMapping("/login")
    public void Login(){

    }
    @PostMapping("/register")
    public void Register(){

    }
    @PostMapping("/logout")
    public void Logout(){

    }
    @PostMapping("/refresh")
    public void Refresh(){

    }
}
