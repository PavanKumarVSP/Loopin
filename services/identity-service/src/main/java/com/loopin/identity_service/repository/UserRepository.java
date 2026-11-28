package com.loopin.identity_service.repository;

import com.loopin.identity_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing user accounts.
 *
 * Provides database operations for creating, retrieving,
 * updating, and deleting users.
 */

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

   Optional<User> findByEmail(String email);

   Optional<User> findByUsername(String userName);

   boolean existsByEmail(String email);

   boolean existsByUsername(String userName);

}
