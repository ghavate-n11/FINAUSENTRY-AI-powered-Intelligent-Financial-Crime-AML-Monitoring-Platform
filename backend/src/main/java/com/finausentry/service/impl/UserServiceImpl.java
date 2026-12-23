package com.finausentry.service.impl;

import com.finausentry.dto.UserDto;
import com.finausentry.exception.ResourceNotFoundException;
import com.finausentry.model.Role;
import com.finausentry.model.User;
import com.finausentry.repository.UserRepository;
import com.finausentry.service.AuditService;
import com.finausentry.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Administrative User & Role Management service (FR-02).
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuditService auditService;

    public UserServiceImpl(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDto::fromEntity)
                .toList();
    }

    @Override
    public UserDto updateUserRole(Long userId, Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setRole(role);
        User saved = userRepository.save(user);
        auditService.recordAction(null, "USER_ROLE_UPDATED", "User", saved.getUsername(), "New role=" + role);
        return UserDto.fromEntity(saved);
    }

    @Override
    public UserDto updateUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setActive(active);
        User saved = userRepository.save(user);
        auditService.recordAction(null, "USER_STATUS_UPDATED", "User", saved.getUsername(), "active=" + active);
        return UserDto.fromEntity(saved);
    }
}
