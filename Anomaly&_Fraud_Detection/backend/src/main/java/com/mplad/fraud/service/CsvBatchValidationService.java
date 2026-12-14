package com.mplad.fraud.service;

import com.mplad.fraud.dto.AiPredictionResponseDto;
import com.mplad.fraud.dto.AiWorkRequestDto;
import com.mplad.fraud.dto.BatchUploadResultDto;
import com.mplad.fraud.entity.AuditAlert;
import com.mplad.fraud.entity.Constituency;
import com.mplad.fraud.entity.MpladWork;
import com.mplad.fraud.entity.Vendor;
import com.mplad.fraud.exception.MalformedRecordException;
import com.mplad.fraud.repository.AuditAlertRepository;
import com.mplad.fraud.repository.ConstituencyRepository;
import com.mplad.fraud.repository.MpladWorkRepository;
import com.mplad.fraud.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Validates and imports uploaded CSV financial sheets using:
 * - Multithreading (ExecutorService) to validate rows in parallel
 * - Custom Exception Handling (MalformedRecordException) for bad rows
 * - Java Streams & Map to detect duplicate bills
 * - Python FastAPI AI service for Isolation Forest anomaly scoring
 */
@Service
public class CsvBatchValidationService {

    private final MpladWorkRepository workRepository;
    private final ConstituencyRepository constituencyRepository;
    private final VendorRepository vendorRepository;
    private final AuditAlertRepository alertRepository;
    private final AiClientService aiClientService;

    public CsvBatchValidationService(MpladWorkRepository workRepository,
                                     ConstituencyRepository constituencyRepository,
                                     VendorRepository vendorRepository,
                                     AuditAlertRepository alertRepository,
                                     AiClientService aiClientService) {
        this.workRepository = workRepository;
        this.constituencyRepository = constituencyRepository;
        this.vendorRepository = vendorRepository;
        this.alertRepository = alertRepository;
        this.aiClientService = aiClientService;
    }

    /**
     * Simple internal holder for one validated CSV row before saving to MySQL.
     */
    private static class ParsedRow {
        int rowNumber;
        String billNumber;
        String projectTitle;
        String category;
        double allocatedAmount;
        double actualSpend;
        LocalDate expectedEndDate;
        LocalDate actualEndDate;
        String status;
        String constituencyName;
        String state;
        String mpName;
        String vendorName;
        String vendorGst;
        String vendorState;
    }

    private static class RowValidationOutcome {
        ParsedRow parsedRow;
        String errorMessage;

        RowValidationOutcome(ParsedRow parsedRow) { this.parsedRow = parsedRow; }
        RowValidationOutcome(String errorMessage) { this.errorMessage = errorMessage; }
    }

    @Transactional
    public BatchUploadResultDto processCsvUpload(MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded CSV file is empty.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("Please upload a valid .csv file.");
        }

        List<String> dataLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine(); // skip header row
            if (header == null) {
                throw new IllegalArgumentException("CSV file has no header or data.");
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    dataLines.add(line);
                }
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read CSV file: " + e.getMessage(), e);
        }

        // 1. Multithreading: Validate CSV rows in parallel using a 4-thread ExecutorService
        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Future<RowValidationOutcome>> futures = new ArrayList<>();

        for (int i = 0; i < dataLines.size(); i++) {
            final int rowNumber = i + 2; // +2 accounts for 1-based index + header row
            final String line = dataLines.get(i);

            futures.add(executor.submit(() -> {
                try {
                    ParsedRow row = parseAndValidateRow(rowNumber, line);
                    return new RowValidationOutcome(row);
                } catch (MalformedRecordException ex) {
                    return new RowValidationOutcome(ex.getMessage());
                }
            }));
        }

        List<ParsedRow> validRows = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (Future<RowValidationOutcome> future : futures) {
            try {
                RowValidationOutcome outcome = future.get();
                if (outcome.parsedRow != null) {
                    validRows.add(outcome.parsedRow);
                } else {
                    errors.add(outcome.errorMessage);
                }
            } catch (Exception e) {
                errors.add("Thread validation error: " + e.getMessage());
            }
        }
        executor.shutdown();

        // 2. Save valid rows into MySQL & check duplicate bills using Map + Streams
        Set<String> existingBills = workRepository.findAll().stream()
                .map(w -> w.getBillNumber().trim().toUpperCase())
                .collect(Collectors.toSet());

        Map<String, Long> batchBillCounts = validRows.stream()
                .collect(Collectors.groupingBy(r -> r.billNumber.trim().toUpperCase(), Collectors.counting()));

        List<MpladWork> savedWorks = new ArrayList<>();
        int duplicateCount = 0;

        for (ParsedRow row : validRows) {
            Constituency constituency = constituencyRepository.findByNameIgnoreCase(row.constituencyName)
                    .orElseGet(() -> constituencyRepository.save(
                            new Constituency(row.constituencyName, row.state, row.mpName, 50000000.0)));

            Vendor vendor = vendorRepository.findByGstNumberIgnoreCase(row.vendorGst)
                    .orElseGet(() -> vendorRepository.save(
                            new Vendor(row.vendorName, row.vendorGst, row.vendorState, false)));

            MpladWork work = new MpladWork();
            work.setBillNumber(row.billNumber);
            work.setProjectTitle(row.projectTitle);
            work.setCategory(row.category);
            work.setAllocatedAmount(row.allocatedAmount);
            work.setActualSpend(row.actualSpend);
            work.setExpectedEndDate(row.expectedEndDate);
            work.setActualEndDate(row.actualEndDate);
            work.setStatus(row.status);
            work.setConstituency(constituency);
            work.setVendor(vendor);
            work.setUploadedBy(username);

            String normalizedBill = row.billNumber.trim().toUpperCase();
            boolean isDup = existingBills.contains(normalizedBill) || batchBillCounts.getOrDefault(normalizedBill, 0L) > 1;
            work.setDuplicateFlag(isDup);
            if (isDup) {
                duplicateCount++;
            }

            existingBills.add(normalizedBill);
            savedWorks.add(workRepository.save(work));
        }

        // Create alerts for duplicate bills
        for (MpladWork work : savedWorks) {
            if (Boolean.TRUE.equals(work.getDuplicateFlag())) {
                alertRepository.save(new AuditAlert(
                        work,
                        "DUPLICATE_BILL",
                        "HIGH",
                        "Duplicate bill number detected: " + work.getBillNumber() + " (" + work.getProjectTitle() + ")"
                ));
            }
        }

        // 3. Call Python FastAPI Isolation Forest AI microservice for anomaly detection
        boolean aiUp = aiClientService.isAiServiceUp();
        int aiAnomaliesCount = 0;

        if (aiUp && !savedWorks.isEmpty()) {
            List<AiWorkRequestDto> aiInputs = new ArrayList<>();
            for (MpladWork work : savedWorks) {
                int delayDays = calculateDelayDays(work);
                long vendorCount = workRepository.countWorksByVendorId(work.getVendor().getId());
                aiInputs.add(new AiWorkRequestDto(
                        work.getId(),
                        work.getBillNumber(),
                        work.getAllocatedAmount(),
                        work.getActualSpend(),
                        delayDays,
                        (int) vendorCount
                ));
            }

            List<AiPredictionResponseDto> predictions = aiClientService.predictBatch(aiInputs);
            Map<Long, AiPredictionResponseDto> predById = predictions.stream()
                    .filter(p -> p.getWorkId() != null)
                    .collect(Collectors.toMap(AiPredictionResponseDto::getWorkId, p -> p, (a, b) -> a));

            for (MpladWork work : savedWorks) {
                AiPredictionResponseDto pred = predById.get(work.getId());
                if (pred != null) {
                    work.setAnomalyFlag(pred.isAnomaly());
                    work.setAnomalyScore(pred.getAnomalyScore());
                    work.setAnomalyReason(pred.getReason());
                    workRepository.save(work);

                    if (pred.isAnomaly()) {
                        aiAnomaliesCount++;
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

        BatchUploadResultDto result = new BatchUploadResultDto();
        result.setTotalRowsProcessed(dataLines.size());
        result.setSavedRows(savedWorks.size());
        result.setMalformedRowsCount(errors.size());
        result.setDuplicateBillsDetected(duplicateCount);
        result.setAiAnomaliesDetected(aiAnomaliesCount);
        result.setAiServiceConnected(aiUp);
        result.setErrors(errors);
        return result;
    }

    /**
     * Parses a single CSV line and throws MalformedRecordException if any field is invalid.
     */
    private ParsedRow parseAndValidateRow(int rowNumber, String line) {
        String[] cols = line.split(",", -1);
        if (cols.length < 14) {
            throw new MalformedRecordException(rowNumber, "Expected 14 columns, found " + cols.length);
        }

        String billNumber = cols[0].trim();
        String projectTitle = cols[1].trim();
        String category = cols[2].trim();
        if (billNumber.isEmpty() || projectTitle.isEmpty()) {
            throw new MalformedRecordException(rowNumber, "bill_number and project_title cannot be empty");
        }

        double allocatedAmount;
        double actualSpend;
        try {
            allocatedAmount = Double.parseDouble(cols[3].trim());
            actualSpend = Double.parseDouble(cols[4].trim());
        } catch (NumberFormatException e) {
            throw new MalformedRecordException(rowNumber, "Invalid number for allocated_amount or actual_spend");
        }

        if (allocatedAmount <= 0 || actualSpend < 0) {
            throw new MalformedRecordException(rowNumber, "allocated_amount must be > 0 and actual_spend >= 0");
        }

        LocalDate expectedEndDate;
        LocalDate actualEndDate = null;
        try {
            expectedEndDate = LocalDate.parse(cols[5].trim());
            String actualDateStr = cols[6].trim();
            if (!actualDateStr.isEmpty()) {
                actualEndDate = LocalDate.parse(actualDateStr);
            }
        } catch (Exception e) {
            throw new MalformedRecordException(rowNumber, "Invalid date format (expected YYYY-MM-DD)");
        }

        String status = cols[7].trim();
        String constituencyName = cols[8].trim();
        String state = cols[9].trim();
        String mpName = cols[10].trim();
        String vendorName = cols[11].trim();
        String vendorGst = cols[12].trim();
        String vendorState = cols[13].trim();

        if (constituencyName.isEmpty() || vendorName.isEmpty() || vendorGst.isEmpty()) {
            throw new MalformedRecordException(rowNumber, "constituency_name, vendor_name, and vendor_gst are required");
        }

        ParsedRow row = new ParsedRow();
        row.rowNumber = rowNumber;
        row.billNumber = billNumber;
        row.projectTitle = projectTitle;
        row.category = category.isEmpty() ? "General" : category;
        row.allocatedAmount = allocatedAmount;
        row.actualSpend = actualSpend;
        row.expectedEndDate = expectedEndDate;
        row.actualEndDate = actualEndDate;
        row.status = status.isEmpty() ? "IN_PROGRESS" : status;
        row.constituencyName = constituencyName;
        row.state = state.isEmpty() ? "Unknown" : state;
        row.mpName = mpName.isEmpty() ? "Unknown" : mpName;
        row.vendorName = vendorName;
        row.vendorGst = vendorGst;
        row.vendorState = vendorState.isEmpty() ? row.state : vendorState;
        return row;
    }

    public static int calculateDelayDays(MpladWork work) {
        LocalDate referenceDate = work.getActualEndDate() != null ? work.getActualEndDate() : LocalDate.now();
        long days = ChronoUnit.DAYS.between(work.getExpectedEndDate(), referenceDate);
        return (int) Math.max(0, days);
    }
}
