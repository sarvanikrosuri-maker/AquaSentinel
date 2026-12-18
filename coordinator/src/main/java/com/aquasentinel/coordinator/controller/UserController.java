package com.aquasentinel.coordinator.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.aquasentinel.coordinator.dto.UserResponse;
import com.aquasentinel.coordinator.service.UserService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/reporters")
    public List<UserResponse> getAllReporters() {
        return userService.getUsersByRole("REPORTER");
    }

    @GetMapping("/technicians")
    public List<UserResponse> getAllTechnicians() {
        return userService.getUsersByRole("TECHNICIAN");
    }

    @GetMapping("/users/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}