package com.recruitcrm.candidate.service;

import com.recruitcrm.candidate.dto.response.UserResponse;
import com.recruitcrm.candidate.enums.UserRole;
import com.recruitcrm.candidate.security.AuthenticatedUser;

import java.util.List;
import java.util.UUID;

public interface UserService {

    List<UserResponse> listAllUsers();

    UserResponse updateUserRole(UUID userId, UserRole newRole, AuthenticatedUser currentUser);
}
