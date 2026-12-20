package com.kanban.service;

import com.kanban.dto.ChangePasswordRequest;
import com.kanban.dto.RegisterRequest;
import com.kanban.dto.UpdateProfileRequest;
import com.kanban.dto.UserResponse;
import com.kanban.entity.User;
import com.kanban.exception.InvalidCurrentPasswordException;
import com.kanban.exception.UserAlreadyExistsException;
import com.kanban.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("Email is already registered");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName());
        user.setEmail(request.email());
        userRepository.save(user);
        return toResponse(user);
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRealName(), user.getEmail());
    }

    @Transactional
    public UserResponse updateProfile(User user, UpdateProfileRequest request) {
        boolean emailTaken = userRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(user.getId()))
                .isPresent();
        if (emailTaken) {
            throw new UserAlreadyExistsException("Email is already registered");
        }
        user.setRealName(request.realName());
        user.setEmail(request.email());
        userRepository.save(user);
        return toResponse(user);
    }

    @Transactional
    public void changePassword(User user, ChangePasswordRequest request) {
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCurrentPasswordException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }
}
