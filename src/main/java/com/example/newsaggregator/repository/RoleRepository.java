package com.example.newsaggregator.repository;

import com.example.newsaggregator.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Finds a role by its name (e.g., "ROLE_USER").
    Optional<Role> findByName(String name);
}