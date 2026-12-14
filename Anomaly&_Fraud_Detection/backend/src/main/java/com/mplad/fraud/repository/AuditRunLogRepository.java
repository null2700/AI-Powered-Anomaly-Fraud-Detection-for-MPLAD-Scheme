package com.mplad.fraud.repository;

import com.mplad.fraud.entity.AuditRunLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditRunLogRepository extends JpaRepository<AuditRunLog, Long> {
    List<AuditRunLog> findTop20ByOrderByRunTimeDesc();
}
