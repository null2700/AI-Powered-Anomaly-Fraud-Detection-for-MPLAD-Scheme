package com.mplad.fraud.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response received from Python FastAPI /predict-batch endpoint.
 */
public class AiPredictionResponseDto {

    @JsonProperty("work_id")
    private Long workId;

    @JsonProperty("bill_number")
    private String billNumber;

    @JsonProperty("is_anomaly")
    private boolean anomaly;

    @JsonProperty("anomaly_score")
    private double anomalyScore;

    private String reason;

    public Long getWorkId() { return workId; }
    public void setWorkId(Long workId) { this.workId = workId; }

    public String getBillNumber() { return billNumber; }
    public void setBillNumber(String billNumber) { this.billNumber = billNumber; }

    public boolean isAnomaly() { return anomaly; }
    public void setAnomaly(boolean anomaly) { this.anomaly = anomaly; }

    public double getAnomalyScore() { return anomalyScore; }
    public void setAnomalyScore(double anomalyScore) { this.anomalyScore = anomalyScore; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
