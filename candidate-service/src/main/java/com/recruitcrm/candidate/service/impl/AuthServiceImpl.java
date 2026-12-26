package com.recruitcrm.candidate.service.impl;

import com.recruitcrm.candidate.dto.request.LoginRequest;
import com.recruitcrm.candidate.dto.request.RegisterRequest;
import com.recruitcrm.candidate.dto.response.AuthResponse;
import com.recruitcrm.candidate.entity.User;
import com.recruitcrm.candidate.enums.UserRole;
import com.recruitcrm.candidate.exception.ConflictException;
import com.recruitcrm.candidate.exception.UnauthorizedException;
import com.recruitcrm.candidate.repository.UserRepository;
import com.recruitcrm.candidate.service.AuthService;
import com.recruitcrm.candidate.util.JwtUtil;
import com.recruitcrm.candidate.util.NormalizationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = NormalizationUtil.normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with email '" + email + "' already exists");
        }

        // Public self-registration always creates a CANDIDATE account (never ADMIN)
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.CANDIDATE)
                .build();
        User saved = userRepository.save(user);

        return buildAuthResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = NormalizationUtil.normalizeEmail(request.getEmail());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user);
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresInMs(jwtUtil.getExpirationMs())
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
