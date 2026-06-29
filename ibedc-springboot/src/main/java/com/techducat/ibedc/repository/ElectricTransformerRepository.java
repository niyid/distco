package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.ElectricTransformer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ElectricTransformerRepository extends JpaRepository<ElectricTransformer, Long> {
    Optional<ElectricTransformer> findByTransformerId(String transformerId);
    List<ElectricTransformer> findByGeoStreetId(Long streetId);
}
