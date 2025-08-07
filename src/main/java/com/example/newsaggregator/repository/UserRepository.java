package com.example.newsaggregator.repository;

import com.example.newsaggregator.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user by their email address.
    Optional<User> findByEmail(String email);

    // Finds a user by their unique username.
    Optional<User> findByUsername(String username);

    // Finds a user by either their username or email. Used for logging in.
    Optional<User> findByUsernameOrEmail(String username, String email);

    // Finds a user by their account verification token.
    Optional<User> findByVerificationToken(String token);

    // Finds a user by their password reset token.
    Optional<User> findByResetPasswordToken(String token);

    // Checks if a user with the given username already exists.
    Boolean existsByUsername(String username);

    // Checks if a user with the given email already exists.
    Boolean existsByEmail(String email);
}