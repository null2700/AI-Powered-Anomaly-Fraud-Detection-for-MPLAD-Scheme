package com.mplad.fraud.dto;

import com.mplad.fraud.entity.MpladWork;
import java.util.List;

public class DashboardSummaryDto {
    private long totalWorks;
    private double totalAllocatedAmount;
    private double totalActualSpend;
    private long totalAnomalies;
    private long totalDuplicates;
    private long openAlerts;
    private List<ConstituencySummaryDto> constituencyBreakdown;
    private List<MpladWork> topRiskyWorks;

    public long getTotalWorks() { return totalWorks; }
    public void setTotalWorks(long totalWorks) { this.totalWorks = totalWorks; }

    public double getTotalAllocatedAmount() { return totalAllocatedAmount; }
    public void setTotalAllocatedAmount(double totalAllocatedAmount) { this.totalAllocatedAmount = totalAllocatedAmount; }

    public double getTotalActualSpend() { return totalActualSpend; }
    public void setTotalActualSpend(double totalActualSpend) { this.totalActualSpend = totalActualSpend; }

    public long getTotalAnomalies() { return totalAnomalies; }
    public void setTotalAnomalies(long totalAnomalies) { this.totalAnomalies = totalAnomalies; }

    public long getTotalDuplicates() { return totalDuplicates; }
    public void setTotalDuplicates(long totalDuplicates) { this.totalDuplicates = totalDuplicates; }

    public long getOpenAlerts() { return openAlerts; }
    public void setOpenAlerts(long openAlerts) { this.openAlerts = openAlerts; }

    public List<ConstituencySummaryDto> getConstituencyBreakdown() { return constituencyBreakdown; }
    public void setConstituencyBreakdown(List<ConstituencySummaryDto> constituencyBreakdown) { this.constituencyBreakdown = constituencyBreakdown; }

    public List<MpladWork> getTopRiskyWorks() { return topRiskyWorks; }
    public void setTopRiskyWorks(List<MpladWork> topRiskyWorks) { this.topRiskyWorks = topRiskyWorks; }
}
