package com.hakan.webproject.infrastructure.token;

import com.hakan.webproject.domain.models.Account;
import com.hakan.webproject.repository.AuthRepo;
import com.hakan.webproject.tool.Formatter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class JwtConfig {

    private final JwtService jwtService;
    private final AuthRepo authRepo;

    // 1) React'in kullandığı /api/** → JWT cookie, session yok
    @Bean
    @Order(1)
    public SecurityFilterChain apiChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())                 // cookie'ler SameSite=Strict
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/categories").permitAll()
                        .requestMatchers("/api/categories/**").hasRole("Admin")
                        .requestMatchers(
                                "/api/tickets/*/assign",
                                "/api/tickets/*/status").hasRole("Admin")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> writeError(res, 401, "Unauthorized"))
                        .accessDeniedHandler((req, res, ex) -> writeError(res, 403, "Forbidden")))
                .addFilterBefore(new JwtMiddleware(jwtService),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // 2) Thymeleaf paneli ve geri kalan her şey → form login + session
    @Bean
    @Order(2)
    public SecurityFilterChain webChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/panel/**").hasRole("Admin")
                        .anyRequest().permitAll())
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults());
        return http.build();
    }

    // Form login'in (panel) kullanıcıyı email ile bulması için
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> {
            Account a = authRepo.findByEmail(Formatter.normalizeEmail(email))
                    .orElseThrow(() -> new UsernameNotFoundException("Not found"));
            return User.withUsername(a.getEmail())
                    .password(a.getPasswordHash())
                    .roles(a.getRole().name())
                    .disabled(!a.isActive())
                    .build();
        };
    }

    private static void writeError(HttpServletResponse res, int status, String msg) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"success\":false,\"data\":null,\"message\":\"" + msg + "\"}");
    }
}