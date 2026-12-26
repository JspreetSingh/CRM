package com.recruitcrm.candidate.dto.response;

import com.recruitcrm.candidate.enums.UserRole;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private String tokenType;
    private long expiresInMs;
    private UUID userId;
    private String email;
    private UserRole role;
}
