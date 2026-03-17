package com.example.bankcards.controller;

import com.example.bankcards.dto.AuthResponse;
import com.example.bankcards.dto.RegistrationRequest;
import com.example.bankcards.dto.RequestLogin;
import com.example.bankcards.dto.RequestTokenRefresh;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "auth", description = "Authentication and authorisation")
@Slf4j
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;

    @Operation(summary = "Login to the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid RequestLogin request){
        User user = authService.login(request);
        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @Operation(summary = "Register a new user")
    @ApiResponses( value = {
        @ApiResponse(responseCode = "200", description = "Registration success"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegistrationRequest request){
        User user = authService.register(request);
        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @Operation(summary="refresh access token")
    @ApiResponses(value={
            @ApiResponse(responseCode= "200" ,description ="Access Token Refreshed"),
            @ApiResponse (responseCode = "400",  description = "Bad Credentials or Invalid JWT format."),
    })
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody @Valid RequestTokenRefresh request){
        String newAccessToken = jwtService.refreshToken(request.refreshToken());
        return ResponseEntity.ok(AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.refreshToken())
                .build());
    }

    private AuthResponse buildAuthResponse(User user) {
        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(user.getId()))
                .refreshToken(jwtService.generateRefreshToken(user.getId()))
                .build();
    }
}

