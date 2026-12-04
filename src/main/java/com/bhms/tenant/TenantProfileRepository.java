package com.bhms.tenant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TenantProfileRepository extends JpaRepository<TenantProfile, Long> {

    Optional<TenantProfile> findByUserAccountUsernameIgnoreCase(String username);

    boolean existsByNationalIdIgnoreCase(String nationalId);

    List<TenantProfile> findAllByOrderByUserAccountFullNameAsc();
}
