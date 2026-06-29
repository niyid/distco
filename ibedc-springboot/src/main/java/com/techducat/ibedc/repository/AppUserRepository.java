package com.techducat.ibedc.repository;

import com.techducat.ibedc.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUserName(String userName);

    @Query("SELECT u FROM AppUser u WHERE u.userName = :username AND u.status = 'ENABLED'")
    Optional<AppUser> findActiveByUserName(@Param("username") String username);
}
