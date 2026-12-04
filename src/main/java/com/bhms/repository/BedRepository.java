package com.bhms.repository;

import com.bhms.entity.Bed;
import com.bhms.enums.BedStatus;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BedRepository extends JpaRepository<Bed, Long> {

    List<Bed> findByRoomIdOrderByBedNumberAsc(Long roomId);

    boolean existsByRoomIdAndBedNumberIgnoreCase(Long roomId, String bedNumber);

    boolean existsByRoomIdAndStatusIn(Long roomId, Collection<BedStatus> statuses);

    List<Bed> findByStatusAndRoomActiveTrue(BedStatus status);

    long countByRoomIdAndStatusIn(Long roomId, Collection<BedStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select bed from Bed bed join fetch bed.room where bed.id = :bedId")
    Optional<Bed> findByIdForUpdate(@Param("bedId") Long bedId);
}
