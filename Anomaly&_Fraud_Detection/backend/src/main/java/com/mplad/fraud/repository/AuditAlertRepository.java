package com.mplad.fraud.repository;

import com.mplad.fraud.entity.AuditAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditAlertRepository extends JpaRepository<AuditAlert, Long> {
    List<AuditAlert> findAllByOrderByCreatedAtDesc();
    long countByResolvedFalse();
    boolean existsByWorkIdAndAlertTypeAndResolvedFalse(Long workId, String alertType);
}
