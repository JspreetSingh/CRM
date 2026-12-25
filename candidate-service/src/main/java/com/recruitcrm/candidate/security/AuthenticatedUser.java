package com.recruitcrm.candidate.security;

import com.recruitcrm.candidate.enums.UserRole;

import java.util.UUID;

public record AuthenticatedUser(UUID id, String email, UserRole role) {

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isCandidate() {
        return role == UserRole.CANDIDATE;
    }
}
