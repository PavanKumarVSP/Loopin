package com.loopin.identity_service.repository;

import com.loopin.identity_service.entity.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing account statuses.
 *
 * Provides database operations for the AccountStatus entity,
 * including retrieving account statuses using their unique status code.
 */

@Repository
public interface AccountStatusRepository extends JpaRepository<AccountStatus,Long> {

    Optional<AccountStatus> findByStatusCode(String statusCode);

}
