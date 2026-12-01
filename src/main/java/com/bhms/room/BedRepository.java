package com.bhms.room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface BedRepository extends JpaRepository<Bed, Long> {

    List<Bed> findByRoomIdOrderByBedNumberAsc(Long roomId);

    boolean existsByRoomIdAndBedNumberIgnoreCase(Long roomId, String bedNumber);

    boolean existsByRoomIdAndStatusIn(Long roomId, Collection<BedStatus> statuses);
}
