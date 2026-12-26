package com.recruitcrm.candidate.service.impl;

import com.recruitcrm.candidate.dto.response.UserResponse;
import com.recruitcrm.candidate.entity.User;
import com.recruitcrm.candidate.enums.UserRole;
import com.recruitcrm.candidate.exception.ForbiddenException;
import com.recruitcrm.candidate.exception.InvalidRequestException;
import com.recruitcrm.candidate.exception.ResourceNotFoundException;
import com.recruitcrm.candidate.repository.UserRepository;
import com.recruitcrm.candidate.security.AuthenticatedUser;
import com.recruitcrm.candidate.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> listAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "createdAt")).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(UUID userId, UserRole newRole, AuthenticatedUser currentUser) {
        if (!currentUser.isAdmin()) {
            throw new ForbiddenException("Only administrators can change user roles");
        }
        if (currentUser.id().equals(userId) && newRole != UserRole.ADMIN) {
            throw new InvalidRequestException("Administrators cannot remove their own ADMIN role");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setRole(newRole);
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
