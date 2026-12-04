package com.bhms.repository;

import com.bhms.entity.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepositRepository extends JpaRepository<Deposit, Long> {
    boolean existsByCheckInId(Long checkInId);
    Optional<Deposit> findByCheckInId(Long checkInId);
}
