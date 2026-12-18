package com.aquasentinel.coordinator.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.aquasentinel.coordinator.dto.UserResponse;
import com.aquasentinel.coordinator.entity.User;
import com.aquasentinel.coordinator.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> getUsersByRole(String role) {

        List<User> users = userRepository.findByRoleIgnoreCase(role);

        return users.stream()
                .map(user -> new UserResponse(
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole()))
                .toList();
    }

    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return new UserResponse(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole());
    }
}