package com.mplad.fraud.controller;

import com.mplad.fraud.entity.AuditAlert;
import com.mplad.fraud.entity.AuditRunLog;
import com.mplad.fraud.service.AuditSchedulerService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Audit & Alert management endpoints.
 * Viewing alerts/logs is available to authenticated users;
 * Triggering an audit or resolving an alert is restricted to ROLE_AUDITOR.
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditSchedulerService auditSchedulerService;

    public AuditController(AuditSchedulerService auditSchedulerService) {
        this.auditSchedulerService = auditSchedulerService;
    }

    @GetMapping("/alerts")
    public List<AuditAlert> getAlerts() {
        return auditSchedulerService.getAllAlerts();
    }

    @GetMapping("/logs")
    public List<AuditRunLog> getAuditLogs() {
        return auditSchedulerService.getRecentLogs();
    }

    @PostMapping("/run")
    @PreAuthorize("hasRole('AUDITOR')")
    public AuditRunLog triggerManualAudit(Authentication authentication) {
        String auditor = authentication != null ? authentication.getName() : "auditor";
        return auditSchedulerService.runFullAudit("MANUAL:" + auditor);
    }

    @PutMapping("/alerts/{id}/resolve")
    @PreAuthorize("hasRole('AUDITOR')")
    public AuditAlert resolveAlert(@PathVariable Long id, Authentication authentication) {
        String auditor = authentication != null ? authentication.getName() : "auditor";
        return auditSchedulerService.resolveAlert(id, auditor);
    }
}
