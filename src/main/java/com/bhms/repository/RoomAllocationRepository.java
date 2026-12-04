package com.bhms.repository;

import com.bhms.entity.RoomAllocation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomAllocationRepository extends JpaRepository<RoomAllocation, Long> {

    boolean existsByApplicationId(Long applicationId);

    List<RoomAllocation> findAllByOrderByReservedAtDesc();

    List<RoomAllocation> findByApplicationTenantProfileUserAccountUsernameIgnoreCaseOrderByReservedAtDesc(
            String username
    );
}
