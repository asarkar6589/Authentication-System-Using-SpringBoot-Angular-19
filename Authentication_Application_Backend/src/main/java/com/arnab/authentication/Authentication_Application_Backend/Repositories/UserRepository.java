package com.arnab.authentication.Authentication_Application_Backend.Repositories;

import com.arnab.authentication.Authentication_Application_Backend.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    public Optional<User> findByEmail(String email);
}
