package com.akash.rideshare.user.repository;

import com.akash.rideshare.user.enums.Role;
import com.akash.rideshare.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    long countByRole(Role role);
    Page<User> findByRole(Role role, Pageable pageable);
}