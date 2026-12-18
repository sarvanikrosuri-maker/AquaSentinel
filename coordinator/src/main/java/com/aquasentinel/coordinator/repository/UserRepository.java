package com.aquasentinel.coordinator.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.coordinator.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByRoleIgnoreCase(String role);

}