package com.recruitcrm.candidate.dto.response;

import com.recruitcrm.candidate.enums.UserRole;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private UUID id;
    private String email;
    private UserRole role;
    private Instant createdAt;
}
