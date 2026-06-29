package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.GeoStreetAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GeoStreetAddressRepository extends JpaRepository<GeoStreetAddress, Long> {
    List<GeoStreetAddress> findByGeoStreetId(Long streetId);
}
