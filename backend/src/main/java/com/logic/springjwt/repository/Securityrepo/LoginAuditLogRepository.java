package com.logic.springjwt.repository.Securityrepo;

import com.logic.springjwt.models.SecurityModel.LoginAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoginAuditLogRepository extends JpaRepository<LoginAuditLog, String> {
    List<LoginAuditLog> findByUsernameOrderByTimestampDesc(String username);
    List<LoginAuditLog> findAllByOrderByTimestampDesc();
}
