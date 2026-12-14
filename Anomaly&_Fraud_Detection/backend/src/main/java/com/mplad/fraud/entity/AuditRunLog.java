package com.mplad.fraud.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Logs each periodic (@Scheduled) or manual audit execution.
 */
@Entity
@Table(name = "audit_run_logs")
public class AuditRunLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "run_time", nullable = false)
    private LocalDateTime runTime = LocalDateTime.now();

    @Column(name = "triggered_by", nullable = false, length = 50)
    private String triggeredBy;

    @Column(name = "total_records_scanned", nullable = false)
    private Integer totalRecordsScanned;

    @Column(name = "duplicates_found", nullable = false)
    private Integer duplicatesFound;

    @Column(name = "ai_anomalies_found", nullable = false)
    private Integer aiAnomaliesFound;

    @Column(length = 500)
    private String notes;

    public AuditRunLog() {
    }

    public AuditRunLog(String triggeredBy, Integer totalRecordsScanned,
                       Integer duplicatesFound, Integer aiAnomaliesFound, String notes) {
        this.runTime = LocalDateTime.now();
        this.triggeredBy = triggeredBy;
        this.totalRecordsScanned = totalRecordsScanned;
        this.duplicatesFound = duplicatesFound;
        this.aiAnomaliesFound = aiAnomaliesFound;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getRunTime() { return runTime; }
    public void setRunTime(LocalDateTime runTime) { this.runTime = runTime; }

    public String getTriggeredBy() { return triggeredBy; }
    public void setTriggeredBy(String triggeredBy) { this.triggeredBy = triggeredBy; }

    public Integer getTotalRecordsScanned() { return totalRecordsScanned; }
    public void setTotalRecordsScanned(Integer totalRecordsScanned) { this.totalRecordsScanned = totalRecordsScanned; }

    public Integer getDuplicatesFound() { return duplicatesFound; }
    public void setDuplicatesFound(Integer duplicatesFound) { this.duplicatesFound = duplicatesFound; }

    public Integer getAiAnomaliesFound() { return aiAnomaliesFound; }
    public void setAiAnomaliesFound(Integer aiAnomaliesFound) { this.aiAnomaliesFound = aiAnomaliesFound; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
