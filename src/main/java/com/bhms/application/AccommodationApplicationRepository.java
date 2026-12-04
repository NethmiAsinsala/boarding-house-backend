package com.bhms.application;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AccommodationApplicationRepository
        extends JpaRepository<AccommodationApplication, Long> {

    List<AccommodationApplication> findByTenantProfileUserAccountUsernameIgnoreCaseOrderBySubmittedAtDesc(
            String username
    );

    List<AccommodationApplication> findAllByOrderBySubmittedAtDesc();

    List<AccommodationApplication> findByStatusOrderBySubmittedAtDesc(ApplicationStatus status);

    boolean existsByTenantProfileIdAndStatusIn(
            Long tenantProfileId,
            Collection<ApplicationStatus> statuses
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from AccommodationApplication application where application.id = :applicationId")
    Optional<AccommodationApplication> findByIdForUpdate(
            @Param("applicationId") Long applicationId
    );
}
