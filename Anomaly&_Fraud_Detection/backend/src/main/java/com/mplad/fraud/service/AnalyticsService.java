package com.mplad.fraud.service;

import com.mplad.fraud.dto.ConstituencySummaryDto;
import com.mplad.fraud.dto.DashboardSummaryDto;
import com.mplad.fraud.entity.MpladWork;
import com.mplad.fraud.repository.AuditAlertRepository;
import com.mplad.fraud.repository.MpladWorkRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Uses Core Java Streams API, Collections (Map, PriorityQueue), and JPA Queries
 * to aggregate fund allocations, group spending by constituency, and find top risky works.
 */
@Service
public class AnalyticsService {

    private final MpladWorkRepository workRepository;
    private final AuditAlertRepository alertRepository;

    public AnalyticsService(MpladWorkRepository workRepository, AuditAlertRepository alertRepository) {
        this.workRepository = workRepository;
        this.alertRepository = alertRepository;
    }

    public DashboardSummaryDto getDashboardSummary() {
        List<MpladWork> allWorks = workRepository.findAll();

        // 1. Java Streams API: calculate overall allocated and spent totals
        double totalAllocated = allWorks.stream()
                .mapToDouble(MpladWork::getAllocatedAmount)
                .sum();

        double totalSpent = allWorks.stream()
                .mapToDouble(MpladWork::getActualSpend)
                .sum();

        long anomalyCount = allWorks.stream()
                .filter(w -> Boolean.TRUE.equals(w.getAnomalyFlag()))
                .count();

        long duplicateCount = allWorks.stream()
                .filter(w -> Boolean.TRUE.equals(w.getDuplicateFlag()))
                .count();

        // 2. Java Streams + Map: group works by constituency name (also supported via SQL JOIN query)
        Map<String, List<MpladWork>> groupedByConstituency = allWorks.stream()
                .collect(Collectors.groupingBy(w -> w.getConstituency().getName()));

        List<ConstituencySummaryDto> constituencySummaries = groupedByConstituency.entrySet().stream()
                .map(entry -> {
                    List<MpladWork> list = entry.getValue();
                    String state = list.get(0).getConstituency().getState();
                    double allocated = list.stream().mapToDouble(MpladWork::getAllocatedAmount).sum();
                    double spent = list.stream().mapToDouble(MpladWork::getActualSpend).sum();
                    long flagged = list.stream()
                            .filter(w -> Boolean.TRUE.equals(w.getAnomalyFlag()) || Boolean.TRUE.equals(w.getDuplicateFlag()))
                            .count();
                    return new ConstituencySummaryDto(entry.getKey(), state, list.size(), allocated, spent, flagged);
                })
                .sorted(Comparator.comparingDouble(ConstituencySummaryDto::getTotalSpent).reversed())
                .collect(Collectors.toList());

        // 3. PriorityQueue (Max-Heap): pick top 5 highest-risk / highest-spend works
        PriorityQueue<MpladWork> topRiskQueue = new PriorityQueue<>(
                Comparator.comparingDouble((MpladWork w) -> w.getAnomalyScore() != null ? w.getAnomalyScore() : 0.0)
                          .thenComparingDouble(MpladWork::getActualSpend)
                          .reversed()
        );
        topRiskQueue.addAll(allWorks);

        List<MpladWork> topRiskyWorks = new ArrayList<>();
        int limit = Math.min(5, topRiskQueue.size());
        for (int i = 0; i < limit; i++) {
            topRiskyWorks.add(topRiskQueue.poll());
        }

        DashboardSummaryDto summary = new DashboardSummaryDto();
        summary.setTotalWorks(allWorks.size());
        summary.setTotalAllocatedAmount(totalAllocated);
        summary.setTotalActualSpend(totalSpent);
        summary.setTotalAnomalies(anomalyCount);
        summary.setTotalDuplicates(duplicateCount);
        summary.setOpenAlerts(alertRepository.countByResolvedFalse());
        summary.setConstituencyBreakdown(constituencySummaries);
        summary.setTopRiskyWorks(topRiskyWorks);
        return summary;
    }

    /**
     * Groups all works by billNumber using Map + Streams and returns only duplicate bills.
     */
    public Map<String, List<MpladWork>> getDuplicateBillGroups() {
        List<MpladWork> allWorks = workRepository.findAll();
        return allWorks.stream()
                .collect(Collectors.groupingBy(w -> w.getBillNumber().trim().toUpperCase()))
                .entrySet().stream()
                .filter(entry -> entry.getValue().size() > 1)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
