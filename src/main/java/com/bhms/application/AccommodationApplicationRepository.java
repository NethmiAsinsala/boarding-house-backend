package com.bhms.application;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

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
}
