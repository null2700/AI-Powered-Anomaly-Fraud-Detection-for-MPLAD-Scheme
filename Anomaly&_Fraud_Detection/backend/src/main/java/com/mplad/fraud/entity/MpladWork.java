package com.mplad.fraud.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a single MPLAD development project and its financial bill record.
 */
@Entity
@Table(name = "mplad_works")
public class MpladWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bill_number", nullable = false, length = 50)
    private String billNumber;

    @Column(name = "project_title", nullable = false, length = 200)
    private String projectTitle;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(name = "allocated_amount", nullable = false)
    private Double allocatedAmount;

    @Column(name = "actual_spend", nullable = false)
    private Double actualSpend;

    @Column(name = "expected_end_date", nullable = false)
    private LocalDate expectedEndDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;

    @Column(nullable = false, length = 40)
    private String status; // COMPLETED, IN_PROGRESS, DELAYED

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "constituency_id", nullable = false)
    private Constituency constituency;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @Column(name = "anomaly_flag", nullable = false)
    private Boolean anomalyFlag = false;

    @Column(name = "anomaly_score", nullable = false)
    private Double anomalyScore = 0.0;

    @Column(name = "anomaly_reason", length = 500)
    private String anomalyReason;

    @Column(name = "duplicate_flag", nullable = false)
    private Boolean duplicateFlag = false;

    @Column(name = "uploaded_by", length = 50)
    private String uploadedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public MpladWork() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBillNumber() { return billNumber; }
    public void setBillNumber(String billNumber) { this.billNumber = billNumber; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Double getAllocatedAmount() { return allocatedAmount; }
    public void setAllocatedAmount(Double allocatedAmount) { this.allocatedAmount = allocatedAmount; }

    public Double getActualSpend() { return actualSpend; }
    public void setActualSpend(Double actualSpend) { this.actualSpend = actualSpend; }

    public LocalDate getExpectedEndDate() { return expectedEndDate; }
    public void setExpectedEndDate(LocalDate expectedEndDate) { this.expectedEndDate = expectedEndDate; }

    public LocalDate getActualEndDate() { return actualEndDate; }
    public void setActualEndDate(LocalDate actualEndDate) { this.actualEndDate = actualEndDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Constituency getConstituency() { return constituency; }
    public void setConstituency(Constituency constituency) { this.constituency = constituency; }

    public Vendor getVendor() { return vendor; }
    public void setVendor(Vendor vendor) { this.vendor = vendor; }

    public Boolean getAnomalyFlag() { return anomalyFlag; }
    public void setAnomalyFlag(Boolean anomalyFlag) { this.anomalyFlag = anomalyFlag; }

    public Double getAnomalyScore() { return anomalyScore; }
    public void setAnomalyScore(Double anomalyScore) { this.anomalyScore = anomalyScore; }

    public String getAnomalyReason() { return anomalyReason; }
    public void setAnomalyReason(String anomalyReason) { this.anomalyReason = anomalyReason; }

    public Boolean getDuplicateFlag() { return duplicateFlag; }
    public void setDuplicateFlag(Boolean duplicateFlag) { this.duplicateFlag = duplicateFlag; }

    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
