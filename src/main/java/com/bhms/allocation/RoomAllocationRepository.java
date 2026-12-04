package com.bhms.allocation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomAllocationRepository extends JpaRepository<RoomAllocation, Long> {

    boolean existsByApplicationId(Long applicationId);

    List<RoomAllocation> findAllByOrderByReservedAtDesc();

    List<RoomAllocation> findByApplicationTenantProfileUserAccountUsernameIgnoreCaseOrderByReservedAtDesc(
            String username
    );
}
