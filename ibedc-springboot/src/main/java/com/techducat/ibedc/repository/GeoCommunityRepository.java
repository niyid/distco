package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.GeoCommunity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GeoCommunityRepository extends JpaRepository<GeoCommunity, Long> {
    List<GeoCommunity> findByGeoLocalityGeoDistrictId(String districtId);
}
