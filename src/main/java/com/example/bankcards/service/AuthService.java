package com.example.bankcards.service;

import com.example.bankcards.dto.RegistrationRequest;
import com.example.bankcards.dto.RequestLogin;
import com.example.bankcards.entity.User;
import jakarta.validation.Valid;

public interface AuthService {
    User login(@Valid RequestLogin requestLogin);

    User register(@Valid RegistrationRequest registrationRequest);
}
