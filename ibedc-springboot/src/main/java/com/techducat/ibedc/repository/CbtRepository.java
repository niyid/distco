package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.Cbt;
import com.techducat.ibedc.values.CaptureType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CbtRepository extends JpaRepository<Cbt, Long> {

    List<Cbt> findByCreatorId(Long trainerId);

    @Query("""
           SELECT c FROM Cbt c JOIN c.students s
           WHERE s.id = :userId
             AND c.captureType = :captureType
             AND c.validityDateStart <= :today
             AND c.validityDateEnd >= :today
           """)
    Optional<Cbt> findActiveForAgent(
            @Param("userId") Long userId,
            @Param("captureType") CaptureType captureType,
            @Param("today") LocalDate today);
}
