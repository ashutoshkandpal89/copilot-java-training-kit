package com.training.repository;

import com.training.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Policy entities.
 * Provides database access methods for Policy CRUD operations.
 */
@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
}
