package com.bhms.repository;

import com.bhms.entity.RateSetting;
import com.bhms.enums.RateStatus;
import com.bhms.enums.RateType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RateSettingRepository extends JpaRepository<RateSetting, Long> {
    boolean existsByRateTypeAndStatus(RateType rateType, RateStatus status);
    List<RateSetting> findAllByOrderByRequestedAtDesc();
    List<RateSetting> findByRateTypeOrderByRequestedAtDesc(RateType rateType);
    List<RateSetting> findByStatusOrderByRequestedAtDesc(RateStatus status);
    List<RateSetting> findByRateTypeAndStatusOrderByRequestedAtDesc(RateType rateType, RateStatus status);
    Optional<RateSetting> findFirstByRateTypeAndStatusAndEffectiveFromLessThanEqualOrderByEffectiveFromDesc(
            RateType rateType,
            RateStatus status,
            LocalDate date
    );
}
