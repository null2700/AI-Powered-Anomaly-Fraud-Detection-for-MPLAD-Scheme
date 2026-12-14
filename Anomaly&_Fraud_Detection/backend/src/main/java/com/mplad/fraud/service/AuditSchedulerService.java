package com.mplad.fraud.service;

import com.mplad.fraud.dto.AiPredictionResponseDto;
import com.mplad.fraud.dto.AiWorkRequestDto;
import com.mplad.fraud.entity.AuditAlert;
import com.mplad.fraud.entity.AuditRunLog;
import com.mplad.fraud.entity.MpladWork;
import com.mplad.fraud.exception.ResourceNotFoundException;
import com.mplad.fraud.repository.AuditAlertRepository;
import com.mplad.fraud.repository.AuditRunLogRepository;
import com.mplad.fraud.repository.MpladWorkRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Runs periodic background audits (@Scheduled) as well as manual audits triggered by an Auditor.
 * Scans all works in MySQL for duplicate bills and calls the Python AI service for anomaly detection.
 */
@Service
public class AuditSchedulerService {

    private final MpladWorkRepository workRepository;
    private final AuditAlertRepository alertRepository;
    private final AuditRunLogRepository runLogRepository;
    private final AiClientService aiClientService;

    public AuditSchedulerService(MpladWorkRepository workRepository,
                                 AuditAlertRepository alertRepository,
                                 AuditRunLogRepository runLogRepository,
                                 AiClientService aiClientService) {
        this.workRepository = workRepository;
        this.alertRepository = alertRepository;
        this.runLogRepository = runLogRepository;
        this.aiClientService = aiClientService;
    }

    /**
     * Automatically runs every 5 minutes (300,000 ms) in the background.
     */
    @Scheduled(fixedRate = 300000, initialDelay = 60000)
    public void scheduledPeriodicAudit() {
        runFullAudit("SYSTEM_SCHEDULER");
    }

    @Transactional
    public AuditRunLog runFullAudit(String triggeredBy) {
        List<MpladWork> allWorks = workRepository.findAll();
        if (allWorks.isEmpty()) {
            return runLogRepository.save(new AuditRunLog(triggeredBy, 0, 0, 0, "No records to scan."));
        }

        // 1. Detect duplicate bills using Java Streams + Map grouping
        Map<String, List<MpladWork>> byBill = allWorks.stream()
                .collect(Collectors.groupingBy(w -> w.getBillNumber().trim().toUpperCase()));

        int duplicatesFound = 0;
        for (Map.Entry<String, List<MpladWork>> entry : byBill.entrySet()) {
            boolean isDup = entry.getValue().size() > 1;
            for (MpladWork work : entry.getValue()) {
                work.setDuplicateFlag(isDup);
                if (isDup) {
                    duplicatesFound++;
                    if (!alertRepository.existsByWorkIdAndAlertTypeAndResolvedFalse(work.getId(), "DUPLICATE_BILL")) {
                        alertRepository.save(new AuditAlert(
                                work,
                                "DUPLICATE_BILL",
                                "HIGH",
                                "Duplicate bill detected during audit: " + work.getBillNumber()
                        ));
                    }
                }
            }
        }

        // 2. Call Python FastAPI Isolation Forest AI service
        boolean aiUp = aiClientService.isAiServiceUp();
        int aiAnomaliesFound = 0;

        if (aiUp) {
            Map<Long, Long> vendorWorkCounts = allWorks.stream()
                    .collect(Collectors.groupingBy(w -> w.getVendor().getId(), Collectors.counting()));

            List<AiWorkRequestDto> aiRequests = allWorks.stream()
                    .map(w -> new AiWorkRequestDto(
                            w.getId(),
                            w.getBillNumber(),
                            w.getAllocatedAmount(),
                            w.getActualSpend(),
                            CsvBatchValidationService.calculateDelayDays(w),
                            vendorWorkCounts.getOrDefault(w.getVendor().getId(), 1L).intValue()
                    ))
                    .collect(Collectors.toList());

            List<AiPredictionResponseDto> predictions = aiClientService.predictBatch(aiRequests);
            Map<Long, AiPredictionResponseDto> predMap = predictions.stream()
                    .filter(p -> p.getWorkId() != null)
                    .collect(Collectors.toMap(AiPredictionResponseDto::getWorkId, p -> p, (a, b) -> a));

            for (MpladWork work : allWorks) {
                AiPredictionResponseDto pred = predMap.get(work.getId());
                if (pred != null) {
                    work.setAnomalyFlag(pred.isAnomaly());
                    work.setAnomalyScore(pred.getAnomalyScore());
                    work.setAnomalyReason(pred.getReason());

                    if (pred.isAnomaly()) {
                        aiAnomaliesFound++;
                        if (!alertRepository.existsByWorkIdAndAlertTypeAndResolvedFalse(work.getId(), "AI_ANOMALY")) {
                            String severity = pred.getAnomalyScore() >= 0.65 ? "HIGH" : "MEDIUM";
                            alertRepository.save(new AuditAlert(
                                    work,
                                    "AI_ANOMALY",
                                    severity,
                                    "AI Flag (score " + pred.getAnomalyScore() + "): " + pred.getReason()
                            ));
                        }
                    }
                }
            }
        }

        workRepository.saveAll(allWorks);

        String notes = aiUp
                ? "Full scan completed with Python AI Isolation Forest."
                : "Duplicate scan completed. Python AI service was offline (start uvicorn on port 8000).";

        return runLogRepository.save(new AuditRunLog(
                triggeredBy,
                allWorks.size(),
                duplicatesFound,
                aiAnomaliesFound,
                notes
        ));
    }

    public List<AuditAlert> getAllAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<AuditRunLog> getRecentLogs() {
        return runLogRepository.findTop20ByOrderByRunTimeDesc();
    }

    @Transactional
    public AuditAlert resolveAlert(Long alertId, String auditorUsername) {
        AuditAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("AuditAlert not found with id: " + alertId));
        alert.setResolved(true);
        alert.setResolvedBy(auditorUsername);
        return alertRepository.save(alert);
    }
}
