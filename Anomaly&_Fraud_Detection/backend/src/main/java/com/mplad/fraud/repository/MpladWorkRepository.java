package com.mplad.fraud.repository;

import com.mplad.fraud.dto.ConstituencySummaryDto;
import com.mplad.fraud.entity.MpladWork;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MpladWorkRepository extends JpaRepository<MpladWork, Long> {

    List<MpladWork> findByOrderByCreatedAtDesc();

    List<MpladWork> findByAnomalyFlagTrueOrDuplicateFlagTrueOrderByAnomalyScoreDesc();

    long countByBillNumberIgnoreCase(String billNumber);

    /**
     * Complex JPQL JOIN + GROUP BY aggregation:
     * Joins MpladWork with Constituency to calculate total works,
     * total allocated funds, total actual spend, and flagged anomalies per constituency.
     */
    @Query("SELECT new com.mplad.fraud.dto.ConstituencySummaryDto(" +
           "c.name, c.state, COUNT(w), COALESCE(SUM(w.allocatedAmount), 0.0), " +
           "COALESCE(SUM(w.actualSpend), 0.0), " +
           "SUM(CASE WHEN (w.anomalyFlag = true OR w.duplicateFlag = true) THEN 1L ELSE 0L END)) " +
           "FROM MpladWork w JOIN w.constituency c " +
           "GROUP BY c.id, c.name, c.state " +
           "ORDER BY SUM(w.actualSpend) DESC")
    List<ConstituencySummaryDto> getConstituencySpendingSummary();

    /**
     * Counts how many projects are assigned to a specific vendor (used for vendor pattern detection).
     */
    @Query("SELECT COUNT(w) FROM MpladWork w WHERE w.vendor.id = :vendorId")
    long countWorksByVendorId(@Param("vendorId") Long vendorId);

    /**
     * Finds bill numbers that appear more than once in the database.
     */
    @Query("SELECT LOWER(w.billNumber) FROM MpladWork w GROUP BY LOWER(w.billNumber) HAVING COUNT(w) > 1")
    List<String> findDuplicateBillNumbers();
}
