package com.example.jwtauth.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.jwtauth.model.User;
import com.example.jwtauth.model.enums.Role;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // roles is an array in MongoDB: { roles: "ADMIN" } matches documents whose array contains ADMIN
    long countByRolesContaining(Role role);

    List<User> findTop5ByOrderByCreatedAtDesc();
}
