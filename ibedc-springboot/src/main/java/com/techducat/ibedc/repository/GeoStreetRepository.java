package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.GeoStreet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GeoStreetRepository extends JpaRepository<GeoStreet, Long> {

    @Query("""
           SELECT s FROM GeoStreet s
           WHERE s.geoCommunity.geoLocality.geoDistrict.id = :districtId
           """)
    List<GeoStreet> findByDistrictId(@Param("districtId") String districtId);

    /** Streets not yet surveyed (no points recorded, no rangeMax set) */
    @Query("""
           SELECT s FROM GeoStreet s
           WHERE s.geoCommunity.geoLocality.geoDistrict.id = :districtId
             AND s.rangeMax IS NULL
             AND s.streetPoints IS EMPTY
           """)
    List<GeoStreet> findUnsurveyedByDistrictId(@Param("districtId") String districtId);

    /** Streets that have at least one verified address capture item */
    @Query("""
           SELECT DISTINCT s FROM GeoStreet s
           JOIN CaptureScheduleItemAddress a ON a.geoStreet = s
           WHERE s.geoCommunity.geoLocality.geoDistrict.id = :districtId
             AND a.captureStatus = 'VERIFIED'
           """)
    List<GeoStreet> findWithVerifiedAddressesByDistrictId(@Param("districtId") String districtId);

    List<GeoStreet> findByGeoCommunityId(Long communityId);
}
