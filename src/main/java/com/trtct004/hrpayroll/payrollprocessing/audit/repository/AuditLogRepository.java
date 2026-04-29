package com.trtct004.hrpayroll.payrollprocessing.audit.repository;

import com.trtct004.hrpayroll.payrollprocessing.audit.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * FR-P02: Repository for audit log persistence and retrieval.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

    /**
     * Find all audit entries for a specific entity, ordered by most recent first.
     */
    List<AuditLogEntity> findByEntityTypeAndEntityIdOrderByChangedAtDesc(String entityType, String entityId);

    /**
     * Find all audit entries within a date range, ordered by most recent first.
     */
    List<AuditLogEntity> findByChangedAtBetweenOrderByChangedAtDesc(LocalDateTime from, LocalDateTime to);

    /**
     * Find all audit entries for a given entity type, ordered by most recent first.
     */
    List<AuditLogEntity> findByEntityTypeOrderByChangedAtDesc(String entityType);

    /**
     * Retrieve the 50 most recent audit log entries.
     */
    List<AuditLogEntity> findTop50ByOrderByChangedAtDesc();
}
