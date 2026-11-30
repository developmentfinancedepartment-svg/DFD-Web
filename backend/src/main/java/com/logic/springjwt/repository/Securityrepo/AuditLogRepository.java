package com.logic.springjwt.repository.Securityrepo;

import com.logic.springjwt.models.SecurityModel.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    List<AuditLog> findAllByOrderByTimestampDesc();

    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:status IS NULL OR :status = '' OR UPPER(a.status) = UPPER(:status)) AND " +
           "(:search IS NULL OR :search = '' OR " +
           " LOWER(a.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(a.ipAddress) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(a.action) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(a.entityType) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(a.details) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findWithFilters(@Param("status") String status,
                                  @Param("search") String search,
                                  Pageable pageable);

    long countByStatus(String status);

    long countByAction(String action);

    AuditLog findFirstByActionOrderByTimestampDesc(String action);

    AuditLog findFirstByOrderByTimestampDesc();
}
