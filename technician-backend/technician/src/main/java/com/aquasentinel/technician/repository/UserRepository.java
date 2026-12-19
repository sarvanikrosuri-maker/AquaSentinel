package com.aquasentinel.technician.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.aquasentinel.technician.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

}