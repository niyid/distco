package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.CaptureSchedule;
import com.techducat.ibedc.values.CaptureType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CaptureScheduleRepository extends JpaRepository<CaptureSchedule, Long> {

    Optional<CaptureSchedule> findByGeoDistrictIdAndCaptureTypeAndStartDateIsNull(
            String districtId, CaptureType captureType);

    List<CaptureSchedule> findByGeoDistrictIdAndCaptureType(
            String districtId, CaptureType captureType);

    @Query("""
           SELECT s FROM CaptureSchedule s
           JOIN s.assignedAgents a
           WHERE a.id = :userId
             AND s.captureType = :captureType
             AND s.startDate = :date
           """)
    Optional<CaptureSchedule> findByAgentAndTypeAndDate(
            @Param("userId") Long userId,
            @Param("captureType") CaptureType captureType,
            @Param("date") LocalDate date);
}
