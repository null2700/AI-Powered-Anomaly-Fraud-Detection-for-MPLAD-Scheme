package com.mplad.fraud.controller;

import com.mplad.fraud.dto.BatchUploadResultDto;
import com.mplad.fraud.dto.ConstituencySummaryDto;
import com.mplad.fraud.dto.DashboardSummaryDto;
import com.mplad.fraud.entity.MpladWork;
import com.mplad.fraud.repository.MpladWorkRepository;
import com.mplad.fraud.service.AiClientService;
import com.mplad.fraud.service.AnalyticsService;
import com.mplad.fraud.service.CsvBatchValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Endpoints for viewing MPLAD works, dashboard analytics, and uploading CSV sheets.
 * Accessible to both ROLE_OFFICER and ROLE_AUDITOR.
 */
@RestController
@RequestMapping("/api/works")
public class WorkController {

    private final MpladWorkRepository workRepository;
    private final AnalyticsService analyticsService;
    private final CsvBatchValidationService csvBatchValidationService;
    private final AiClientService aiClientService;

    public WorkController(MpladWorkRepository workRepository,
                          AnalyticsService analyticsService,
                          CsvBatchValidationService csvBatchValidationService,
                          AiClientService aiClientService) {
        this.workRepository = workRepository;
        this.analyticsService = analyticsService;
        this.csvBatchValidationService = csvBatchValidationService;
        this.aiClientService = aiClientService;
    }

    @GetMapping
    public List<MpladWork> getAllWorks() {
        return workRepository.findByOrderByCreatedAtDesc();
    }

    @GetMapping("/flagged")
    public List<MpladWork> getFlaggedWorks() {
        return workRepository.findByAnomalyFlagTrueOrDuplicateFlagTrueOrderByAnomalyScoreDesc();
    }

    @GetMapping("/summary")
    public DashboardSummaryDto getDashboardSummary() {
        return analyticsService.getDashboardSummary();
    }

    @GetMapping("/constituencies-sql")
    public List<ConstituencySummaryDto> getConstituencySummaryViaSql() {
        return workRepository.getConstituencySpendingSummary();
    }

    @GetMapping("/duplicates")
    public Map<String, List<MpladWork>> getDuplicateBills() {
        return analyticsService.getDuplicateBillGroups();
    }

    @GetMapping("/ai-status")
    public Map<String, Object> getAiStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("aiServiceUp", aiClientService.isAiServiceUp());
        return status;
    }

    @PostMapping("/upload")
    public ResponseEntity<BatchUploadResultDto> uploadCsv(@RequestParam("file") MultipartFile file,
                                                          Authentication authentication) {
        String username = authentication != null ? authentication.getName() : "unknown";
        BatchUploadResultDto result = csvBatchValidationService.processCsvUpload(file, username);
        return ResponseEntity.ok(result);
    }
}
