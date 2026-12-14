package com.mplad.fraud.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request body sent from Spring Boot to Python FastAPI /predict-batch endpoint.
 */
public class AiWorkRequestDto {

    @JsonProperty("work_id")
    private Long workId;

    @JsonProperty("bill_number")
    private String billNumber;

    @JsonProperty("allocated_amount")
    private double allocatedAmount;

    @JsonProperty("actual_spend")
    private double actualSpend;

    @JsonProperty("delay_days")
    private int delayDays;

    @JsonProperty("vendor_work_count")
    private int vendorWorkCount;

    public AiWorkRequestDto() {
    }

    public AiWorkRequestDto(Long workId, String billNumber, double allocatedAmount,
                            double actualSpend, int delayDays, int vendorWorkCount) {
        this.workId = workId;
        this.billNumber = billNumber;
        this.allocatedAmount = allocatedAmount;
        this.actualSpend = actualSpend;
        this.delayDays = delayDays;
        this.vendorWorkCount = vendorWorkCount;
    }

    public Long getWorkId() { return workId; }
    public void setWorkId(Long workId) { this.workId = workId; }

    public String getBillNumber() { return billNumber; }
    public void setBillNumber(String billNumber) { this.billNumber = billNumber; }

    public double getAllocatedAmount() { return allocatedAmount; }
    public void setAllocatedAmount(double allocatedAmount) { this.allocatedAmount = allocatedAmount; }

    public double getActualSpend() { return actualSpend; }
    public void setActualSpend(double actualSpend) { this.actualSpend = actualSpend; }

    public int getDelayDays() { return delayDays; }
    public void setDelayDays(int delayDays) { this.delayDays = delayDays; }

    public int getVendorWorkCount() { return vendorWorkCount; }
    public void setVendorWorkCount(int vendorWorkCount) { this.vendorWorkCount = vendorWorkCount; }
}
