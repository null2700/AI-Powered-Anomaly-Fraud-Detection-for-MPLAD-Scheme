package com.mplad.fraud.dto;

public class ConstituencySummaryDto {
    private String constituencyName;
    private String state;
    private long totalWorks;
    private double totalAllocated;
    private double totalSpent;
    private long flaggedWorks;

    public ConstituencySummaryDto(String constituencyName, String state, long totalWorks,
                                  double totalAllocated, double totalSpent, long flaggedWorks) {
        this.constituencyName = constituencyName;
        this.state = state;
        this.totalWorks = totalWorks;
        this.totalAllocated = totalAllocated;
        this.totalSpent = totalSpent;
        this.flaggedWorks = flaggedWorks;
    }

    public String getConstituencyName() { return constituencyName; }
    public String getState() { return state; }
    public long getTotalWorks() { return totalWorks; }
    public double getTotalAllocated() { return totalAllocated; }
    public double getTotalSpent() { return totalSpent; }
    public long getFlaggedWorks() { return flaggedWorks; }
}
