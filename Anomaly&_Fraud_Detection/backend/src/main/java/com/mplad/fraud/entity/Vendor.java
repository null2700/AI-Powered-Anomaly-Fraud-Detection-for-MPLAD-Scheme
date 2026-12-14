package com.mplad.fraud.entity;

import jakarta.persistence.*;

/**
 * Represents a Contractor / Vendor executing MPLAD public works.
 */
@Entity
@Table(name = "vendors")
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "gst_number", nullable = false, unique = true, length = 30)
    private String gstNumber;

    @Column(name = "registration_state", nullable = false, length = 100)
    private String registrationState;

    @Column(name = "risk_flag", nullable = false)
    private Boolean riskFlag = false;

    public Vendor() {
    }

    public Vendor(String name, String gstNumber, String registrationState, Boolean riskFlag) {
        this.name = name;
        this.gstNumber = gstNumber;
        this.registrationState = registrationState;
        this.riskFlag = riskFlag;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGstNumber() { return gstNumber; }
    public void setGstNumber(String gstNumber) { this.gstNumber = gstNumber; }

    public String getRegistrationState() { return registrationState; }
    public void setRegistrationState(String registrationState) { this.registrationState = registrationState; }

    public Boolean getRiskFlag() { return riskFlag; }
    public void setRiskFlag(Boolean riskFlag) { this.riskFlag = riskFlag; }
}
