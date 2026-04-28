package com.user.management.service;

import com.user.management.dto.UpdateUserRequest;
import com.user.management.dto.UserResponse;
import com.user.management.model.Role;
import com.user.management.model.User;
import com.user.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ---- Queries ----

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        return toResponse(findById(id));
    }

    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findByRole(role).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public UserResponse getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        return toResponse(user);
    }

    // ---- Mutations (ADMIN) ----

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findById(id);
        applyUpdates(user, request);
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateSelf(UpdateUserRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        // Self-update cannot change role, enabled flag, or lock status
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getEmail() != null)    user.setEmail(request.getEmail());
        if (request.getPassword() != null) user.setPassword(passwordEncoder.encode(request.getPassword()));

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.delete(findById(id));
    }

    @Transactional
    public UserResponse lockUser(Long id) {
        User user = findById(id);
        user.setAccountNonLocked(false);
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse unlockUser(Long id) {
        User user = findById(id);
        user.setAccountNonLocked(true);
        return toResponse(userRepository.save(user));
    }

    // ---- Helpers ----

    private void applyUpdates(User user, UpdateUserRequest req) {
        if (req.getFullName() != null)        user.setFullName(req.getFullName());
        if (req.getEmail() != null)            user.setEmail(req.getEmail());
        if (req.getPassword() != null)         user.setPassword(passwordEncoder.encode(req.getPassword()));
        if (req.getRole() != null)             user.setRole(req.getRole());
        if (req.getEnabled() != null)          user.setEnabled(req.getEnabled());
        if (req.getAccountNonLocked() != null) user.setAccountNonLocked(req.getAccountNonLocked());
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    public UserResponse toResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .username(u.getUsername())
                .email(u.getEmail())
                .role(u.getRole())
                .enabled(u.isEnabled())
                .accountNonLocked(u.isAccountNonLocked())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }
}
