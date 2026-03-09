package com.example.bankcards.service;

public interface JwtService {
    String refreshToken(String request);
    String generateAccessToken(Long userId);
    String generateRefreshToken(Long userId);
}
