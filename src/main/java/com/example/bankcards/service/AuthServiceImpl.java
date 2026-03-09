package com.example.bankcards.service;

import com.example.bankcards.dto.RegistrationRequest;
import com.example.bankcards.dto.RequestLogin;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.UserAlreadyExistException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public User login(RequestLogin requestLogin) {
        User user = userRepository.findByEmail(requestLogin.email())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        if (!passwordEncoder.matches(requestLogin.password(), user.getPassword())){
            throw new BadCredentialsException("Invalid password");
        }
        return user;
    }

    @Override
    @Transactional
    public User register(RegistrationRequest registrationRequest) {
        if (userRepository.existByEmail(registrationRequest.email())){
            throw new UserAlreadyExistException("User with this email already registered");
        }
        User user = new User();
        user.setUsername(registrationRequest.username());
        user.setPassword(registrationRequest.password());
        user.setEmail(registrationRequest.email());
        return userRepository.save(user);
    }
}
