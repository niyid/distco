package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.GeoState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GeoStateRepository extends JpaRepository<GeoState, Long> {
    List<GeoState> findByCountryCode(String countryCode);
}
