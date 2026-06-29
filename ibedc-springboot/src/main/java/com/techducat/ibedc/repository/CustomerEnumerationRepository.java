package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.CustomerEnumeration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CustomerEnumerationRepository extends JpaRepository<CustomerEnumeration, Long> {

    List<CustomerEnumeration> findByRegDate(LocalDate regDate);

    @Query("""
           SELECT e FROM CustomerEnumeration e
           WHERE LOWER(e.customerName) LIKE LOWER(CONCAT('%', :param, '%'))
              OR LOWER(e.accountNumber) LIKE LOWER(CONCAT('%', :param, '%'))
              OR LOWER(e.phoneNumber) LIKE LOWER(CONCAT('%', :param, '%'))
           """)
    List<CustomerEnumeration> search(@Param("param") String param);
}
