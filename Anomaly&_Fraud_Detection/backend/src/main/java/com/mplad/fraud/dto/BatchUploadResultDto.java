package com.mplad.fraud.dto;

import java.util.ArrayList;
import java.util.List;

public class BatchUploadResultDto {
    private int totalRowsProcessed;
    private int savedRows;
    private int malformedRowsCount;
    private int duplicateBillsDetected;
    private int aiAnomaliesDetected;
    private boolean aiServiceConnected;
    private List<String> errors = new ArrayList<>();

    public int getTotalRowsProcessed() { return totalRowsProcessed; }
    public void setTotalRowsProcessed(int totalRowsProcessed) { this.totalRowsProcessed = totalRowsProcessed; }

    public int getSavedRows() { return savedRows; }
    public void setSavedRows(int savedRows) { this.savedRows = savedRows; }

    public int getMalformedRowsCount() { return malformedRowsCount; }
    public void setMalformedRowsCount(int malformedRowsCount) { this.malformedRowsCount = malformedRowsCount; }

    public int getDuplicateBillsDetected() { return duplicateBillsDetected; }
    public void setDuplicateBillsDetected(int duplicateBillsDetected) { this.duplicateBillsDetected = duplicateBillsDetected; }

    public int getAiAnomaliesDetected() { return aiAnomaliesDetected; }
    public void setAiAnomaliesDetected(int aiAnomaliesDetected) { this.aiAnomaliesDetected = aiAnomaliesDetected; }

    public boolean isAiServiceConnected() { return aiServiceConnected; }
    public void setAiServiceConnected(boolean aiServiceConnected) { this.aiServiceConnected = aiServiceConnected; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
}
