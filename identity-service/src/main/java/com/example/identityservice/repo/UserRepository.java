package com.example.identityservice.repo;

import com.example.identityservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// @Repository marks this interface as a Data Access Object (DAO).
@org.springframework.stereotype.Repository
public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
}

