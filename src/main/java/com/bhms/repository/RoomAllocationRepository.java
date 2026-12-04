package com.bhms.repository;

import com.bhms.entity.RoomAllocation;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomAllocationRepository extends JpaRepository<RoomAllocation, Long> {

    boolean existsByApplicationId(Long applicationId);

    List<RoomAllocation> findAllByOrderByReservedAtDesc();

    List<RoomAllocation> findByApplicationTenantProfileUserAccountUsernameIgnoreCaseOrderByReservedAtDesc(
            String username
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select allocation from RoomAllocation allocation where allocation.id = :allocationId")
    Optional<RoomAllocation> findByIdForUpdate(@Param("allocationId") Long allocationId);
}
