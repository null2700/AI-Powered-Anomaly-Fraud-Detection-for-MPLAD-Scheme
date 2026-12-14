package com.mplad.fraud.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a fraud or anomaly alert generated for Auditors to review.
 */
@Entity
@Table(name = "audit_alerts")
public class AuditAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "work_id", nullable = false)
    private MpladWork work;

    @Column(name = "alert_type", nullable = false, length = 50)
    private String alertType; // DUPLICATE_BILL or AI_ANOMALY

    @Column(nullable = false, length = 20)
    private String severity; // HIGH, MEDIUM, LOW

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private Boolean resolved = false;

    @Column(name = "resolved_by", length = 50)
    private String resolvedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuditAlert() {
    }

    public AuditAlert(MpladWork work, String alertType, String severity, String message) {
        this.work = work;
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.resolved = false;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MpladWork getWork() { return work; }
    public void setWork(MpladWork work) { this.work = work; }

    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Boolean getResolved() { return resolved; }
    public void setResolved(Boolean resolved) { this.resolved = resolved; }

    public String getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
