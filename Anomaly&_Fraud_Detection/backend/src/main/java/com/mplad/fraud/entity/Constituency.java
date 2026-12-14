package com.mplad.fraud.entity;

import jakarta.persistence.*;

/**
 * Represents an MP Constituency receiving MPLAD funds.
 */
@Entity
@Table(name = "constituencies")
public class Constituency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(name = "mp_name", nullable = false, length = 100)
    private String mpName;

    @Column(name = "total_budget_allocated", nullable = false)
    private Double totalBudgetAllocated = 50000000.0;

    public Constituency() {
    }

    public Constituency(String name, String state, String mpName, Double totalBudgetAllocated) {
        this.name = name;
        this.state = state;
        this.mpName = mpName;
        this.totalBudgetAllocated = totalBudgetAllocated;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getMpName() { return mpName; }
    public void setMpName(String mpName) { this.mpName = mpName; }

    public Double getTotalBudgetAllocated() { return totalBudgetAllocated; }
    public void setTotalBudgetAllocated(Double totalBudgetAllocated) { this.totalBudgetAllocated = totalBudgetAllocated; }
}
