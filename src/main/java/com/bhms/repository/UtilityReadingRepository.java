package com.bhms.repository;

import com.bhms.entity.UtilityReading;
import com.bhms.enums.UtilityType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilityReadingRepository extends JpaRepository<UtilityReading, Long> {
    boolean existsByRoomIdAndUtilityTypeAndBillingMonth(Long roomId, UtilityType utilityType, String billingMonth);
    Optional<UtilityReading> findFirstByRoomIdAndUtilityTypeOrderByBillingMonthDesc(Long roomId, UtilityType utilityType);
    List<UtilityReading> findAllByOrderByBillingMonthDesc();
    List<UtilityReading> findByRoomIdOrderByBillingMonthDesc(Long roomId);
    List<UtilityReading> findByUtilityTypeOrderByBillingMonthDesc(UtilityType utilityType);
    List<UtilityReading> findByRoomIdAndUtilityTypeOrderByBillingMonthDesc(Long roomId, UtilityType utilityType);
}
