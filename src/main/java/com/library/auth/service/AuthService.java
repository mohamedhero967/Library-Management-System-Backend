package com.library.auth.service;

import com.library.auth.dto.AuthRes;
import com.library.auth.dto.LoginReq;
import com.library.auth.dto.RegisterReq;
import com.library.common.entity.Role;
import com.library.security.JwtService;
import com.library.security.UserDetailsImpl;
import com.library.user.entity.User;
import com.library.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthRes registerCustomer(RegisterReq req) {
        if ((req.getEmail() == null || req.getEmail().isBlank()) &&
                (req.getPhone() == null || req.getPhone().isBlank())) {
            throw new IllegalArgumentException("At least one login identifier (email or phone) is required.");
        }

        if (req.getEmail() != null && userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email is already in use.");
        }
        if (req.getPhone() != null && userRepository.existsByPhone(req.getPhone())) {
            throw new IllegalArgumentException("Phone number is already in use.");
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.CUSTOMER) // Prevents escalating privileges
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(UserDetailsImpl.build(user));
        return AuthRes.builder()
                .token(token)
                .userId(user.getId())
                .role(user.getRole().name())
                .build();
    }

    public AuthRes login(LoginReq req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getIdentifier(), req.getPassword())
        );

        User user = userRepository.findByEmail(req.getIdentifier())
                .orElseGet(() -> userRepository.findByPhone(req.getIdentifier())
                        .orElseThrow(() -> new IllegalArgumentException("User not found")));

        String token = jwtService.generateToken(UserDetailsImpl.build(user));
        return AuthRes.builder()
                .token(token)
                .userId(user.getId())
                .role(user.getRole().name())
                .build();
    }
}