package com.recruitcrm.candidate.security;

import com.recruitcrm.candidate.enums.UserRole;

import java.util.UUID;

public record AuthenticatedUser(UUID id, String email, UserRole role) {

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isEnterprise() {
        return role == UserRole.ENTERPRISE;
    }

    /** True for ADMIN or ENTERPRISE (recruiter/hiring team accounts with pipeline access). */
    public boolean isPrivilegedRecruiter() {
        return isAdmin() || isEnterprise();
    }

    public boolean isCandidate() {
        return role == UserRole.CANDIDATE;
    }
}
