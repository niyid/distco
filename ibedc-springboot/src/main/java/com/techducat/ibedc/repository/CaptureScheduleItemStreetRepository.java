package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.CaptureScheduleItemStreet;
import com.techducat.ibedc.values.CaptureStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CaptureScheduleItemStreetRepository
        extends JpaRepository<CaptureScheduleItemStreet, Long> {

    @Query("""
           SELECT i FROM CaptureScheduleItemStreet i
           WHERE i.captureSchedule.id = :scheduleId
             AND i.scheduleAgent.id = :agentId
             AND i.captureStatus IS NULL
           ORDER BY i.id
           """)
    List<CaptureScheduleItemStreet> findPendingByScheduleAndAgent(
            @Param("scheduleId") Long scheduleId,
            @Param("agentId") Long agentId);

    @Modifying
    @Query("""
           UPDATE CaptureScheduleItem i
           SET i.captureStatus = :verified
           WHERE i.captureSchedule.id = :scheduleId
             AND i.captureStatus = :completed
           """)
    int bulkVerifyCompletedItems(
            @Param("scheduleId") Long scheduleId,
            @Param("completed") CaptureStatus completed,
            @Param("verified") CaptureStatus verified);
}
