package com.bhms.repository;

import com.bhms.entity.CheckIn;
import com.bhms.enums.CheckInStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    boolean existsByAllocationId(Long allocationId);
    List<CheckIn> findAllByOrderByCreatedAtDesc();
    List<CheckIn> findByStatusOrderByCreatedAtDesc(CheckInStatus status);
    List<CheckIn> findByAllocationApplicationTenantProfileUserAccountUsernameIgnoreCaseOrderByCreatedAtDesc(String username);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select checkIn from CheckIn checkIn where checkIn.id = :checkInId")
    Optional<CheckIn> findByIdForUpdate(@Param("checkInId") Long checkInId);
}
