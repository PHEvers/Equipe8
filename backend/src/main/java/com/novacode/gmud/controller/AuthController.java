package com.novacode.gmud.controller;

import java.util.Comparator;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.novacode.gmud.config.JwtProperties;
import com.novacode.gmud.dto.request.LoginRequestDto;
import com.novacode.gmud.dto.request.RefreshTokenRequestDto;
import com.novacode.gmud.dto.response.AuthTokenResponseDto;
import com.novacode.gmud.security.JwtTokenProvider;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticação", description = "Login e renovação de tokens")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;
    private final JwtProperties jwtProperties;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            UserDetailsService userDetailsService,
            JwtProperties jwtProperties) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
        this.jwtProperties = jwtProperties;
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica usuário e emite tokens")
    public ResponseEntity<AuthTokenResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        return ResponseEntity.ok(createTokens((UserDetails) authentication.getPrincipal()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renova o token de acesso usando um refresh token")
    public ResponseEntity<AuthTokenResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto request) {
        if (!jwtTokenProvider.validateRefreshToken(request.refreshToken())) {
            return ResponseEntity.status(401).build();
        }
        String username = jwtTokenProvider.getUsername(request.refreshToken());
        return ResponseEntity.ok(createTokens(userDetailsService.loadUserByUsername(username)));
    }

    private AuthTokenResponseDto createTokens(UserDetails user) {
        String role = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted(Comparator.naturalOrder())
                .findFirst()
                .orElse("ROLE_USER");
        return new AuthTokenResponseDto(
                jwtTokenProvider.createToken(user.getUsername(), role),
                jwtTokenProvider.createRefreshToken(user.getUsername()),
                "Bearer",
                jwtProperties.getExpirationMs() / 1000,
                user.getUsername(),
                role);
    }
}
