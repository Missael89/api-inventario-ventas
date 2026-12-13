package com.example.apiinventarioventas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.apiinventarioventas.dto.ApiDtos.LoginRequest;
import com.example.apiinventarioventas.dto.ApiDtos.TokenResponse;
import com.example.apiinventarioventas.error.ApiException;

import jakarta.validation.Valid;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager auth;
    private final JwtEncoder encoder;

    public AuthController(AuthenticationManager auth, JwtEncoder encoder) {
        this.auth = auth;
        this.encoder = encoder;
    }

    @io.swagger.v3.oas.annotations.Operation(security = {})
    @PostMapping("/token")
    public TokenResponse token(@Valid @RequestBody LoginRequest r) {
        try {
            auth.authenticate(new UsernamePasswordAuthenticationToken(r.username(), r.password()));
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        var now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer("api-inventario-ventas").subject(r.username()).issuedAt(now)
                .expiresAt(now.plusSeconds(3600)).build();

        return new TokenResponse(encoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue(),
                "Bearer", 3600);
    }
}
