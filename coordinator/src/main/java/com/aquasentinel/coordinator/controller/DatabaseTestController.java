package com.aquasentinel.coordinator.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseTestController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseTestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/db-test")
    public String testDatabase() {

        String databaseName = jdbcTemplate.queryForObject(
            "SELECT DATABASE()", String.class
        );

        return "Connected successfully to database: " + databaseName;
    }
}