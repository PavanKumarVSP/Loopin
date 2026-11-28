
package com.loopin.identity_service.repository;

import com.loopin.identity_service.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing user roles.
 *
 * Provides database operations for the Role entity,
 * including retrieving roles using their unique role code.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleCode(String roleCode);
}
