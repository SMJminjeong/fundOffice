package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.control.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByTargetTableAndTargetPkOrderByCreatedAtDesc(String targetTable, String targetPk);
}
