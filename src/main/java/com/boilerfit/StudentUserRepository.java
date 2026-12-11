package com.boilerfit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentUserRepository
        extends JpaRepository<StudentUser, Long> {

    Optional<StudentUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
