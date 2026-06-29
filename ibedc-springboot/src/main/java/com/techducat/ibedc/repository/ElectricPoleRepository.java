package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.ElectricPole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ElectricPoleRepository extends JpaRepository<ElectricPole, Long> {

    Optional<ElectricPole> findByPoleId(String poleId);

    @Query("SELECT MAX(p.id) FROM ElectricPole p")
    Optional<Long> findMaxId();

    List<ElectricPole> findByGeoStreetId(Long streetId);
}
