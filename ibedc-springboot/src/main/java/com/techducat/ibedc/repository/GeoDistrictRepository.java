package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.GeoDistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GeoDistrictRepository extends JpaRepository<GeoDistrict, String> {
    List<GeoDistrict> findByGeoStateId(Long stateId);
}
