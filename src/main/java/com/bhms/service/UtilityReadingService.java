package com.bhms.service;

import com.bhms.dto.CreateUtilityReadingRequest;
import com.bhms.dto.UtilityReadingResponse;
import com.bhms.entity.Room;
import com.bhms.entity.UtilityReading;
import com.bhms.enums.UtilityType;
import com.bhms.exception.BusinessRuleException;
import com.bhms.exception.DuplicateResourceException;
import com.bhms.exception.ResourceNotFoundException;
import com.bhms.repository.RoomRepository;
import com.bhms.repository.UtilityReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UtilityReadingService {

    private final UtilityReadingRepository readingRepository;
    private final RoomRepository roomRepository;

    public UtilityReadingService(
            UtilityReadingRepository readingRepository,
            RoomRepository roomRepository
    ) {
        this.readingRepository = readingRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public UtilityReadingResponse recordReading(
            CreateUtilityReadingRequest request,
            String username
    ) {
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found with ID: " + request.roomId()
                ));

        if (!room.isActive()) {
            throw new BusinessRuleException("A reading cannot be recorded for an inactive room.");
        }

        if (readingRepository.existsByRoomIdAndUtilityTypeAndBillingMonth(
                request.roomId(), request.utilityType(), request.billingMonth()
        )) {
            throw new DuplicateResourceException(
                    "A " + request.utilityType() + " reading already exists for " + request.billingMonth()
            );
        }

        UtilityReading previous = readingRepository
                .findFirstByRoomIdAndUtilityTypeOrderByBillingMonthDesc(
                        request.roomId(), request.utilityType()
                )
                .orElse(null);

        BigDecimal previousValue = request.meterReading();
        if (previous != null) {
            YearMonth newMonth = YearMonth.parse(request.billingMonth());
            YearMonth previousMonth = YearMonth.parse(previous.getBillingMonth());
            if (!newMonth.isAfter(previousMonth)) {
                throw new BusinessRuleException(
                        "Billing month must be after the latest recorded month: " + previous.getBillingMonth()
                );
            }
            if (request.meterReading().compareTo(previous.getCurrentReading()) < 0) {
                throw new BusinessRuleException(
                        "Meter reading cannot be lower than the previous reading: "
                                + previous.getCurrentReading()
                );
            }
            previousValue = previous.getCurrentReading();
        }

        UtilityReading reading = new UtilityReading(
                room, request.utilityType(), request.billingMonth(), previousValue,
                request.meterReading(), username
        );
        return UtilityReadingResponse.from(readingRepository.save(reading));
    }

    public List<UtilityReadingResponse> findReadings(Long roomId, UtilityType type) {
        List<UtilityReading> readings;
        if (roomId != null && type != null) {
            readings = readingRepository.findByRoomIdAndUtilityTypeOrderByBillingMonthDesc(roomId, type);
        } else if (roomId != null) {
            readings = readingRepository.findByRoomIdOrderByBillingMonthDesc(roomId);
        } else if (type != null) {
            readings = readingRepository.findByUtilityTypeOrderByBillingMonthDesc(type);
        } else {
            readings = readingRepository.findAllByOrderByBillingMonthDesc();
        }
        return readings.stream().map(UtilityReadingResponse::from).toList();
    }
}
