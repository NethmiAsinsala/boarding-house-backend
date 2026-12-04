package com.bhms.repository;

import com.bhms.entity.TenantProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantProfileRepository extends JpaRepository<TenantProfile, Long> {

    Optional<TenantProfile> findByUserAccountUsernameIgnoreCase(String username);

    boolean existsByNationalIdIgnoreCase(String nationalId);

    List<TenantProfile> findAllByOrderByUserAccountFullNameAsc();
}
