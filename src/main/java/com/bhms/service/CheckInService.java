package com.bhms.service;

import com.bhms.dto.CheckInResponse;
import com.bhms.dto.RecordCheckInPaymentRequest;
import com.bhms.dto.StartCheckInRequest;
import com.bhms.entity.Bed;
import com.bhms.entity.CheckIn;
import com.bhms.entity.Deposit;
import com.bhms.entity.RoomAllocation;
import com.bhms.enums.AllocationStatus;
import com.bhms.enums.BedStatus;
import com.bhms.enums.CheckInStatus;
import com.bhms.exception.BusinessRuleException;
import com.bhms.exception.ResourceNotFoundException;
import com.bhms.repository.BedRepository;
import com.bhms.repository.CheckInRepository;
import com.bhms.repository.DepositRepository;
import com.bhms.repository.RoomAllocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final DepositRepository depositRepository;
    private final RoomAllocationRepository allocationRepository;
    private final BedRepository bedRepository;

    public CheckInService(
            CheckInRepository checkInRepository,
            DepositRepository depositRepository,
            RoomAllocationRepository allocationRepository,
            BedRepository bedRepository
    ) {
        this.checkInRepository = checkInRepository;
        this.depositRepository = depositRepository;
        this.allocationRepository = allocationRepository;
        this.bedRepository = bedRepository;
    }

    @Transactional
    public CheckInResponse startCheckIn(
            Long allocationId,
            StartCheckInRequest request,
            String recorderUsername
    ) {
        RoomAllocation allocation = allocationRepository.findByIdForUpdate(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room allocation not found with ID: " + allocationId
                ));

        if (allocation.getStatus() != AllocationStatus.RESERVED) {
            throw new BusinessRuleException("Only a reserved allocation can begin check-in.");
        }

        if (checkInRepository.existsByAllocationId(allocationId)) {
            throw new BusinessRuleException("Check-in has already started for this allocation.");
        }

        CheckIn checkIn = new CheckIn(allocation, request.checkInDate(), recorderUsername);
        return CheckInResponse.from(checkInRepository.save(checkIn), null);
    }

    @Transactional
    public CheckInResponse recordPayment(
            Long checkInId,
            RecordCheckInPaymentRequest request,
            String accountantUsername
    ) {
        CheckIn checkIn = checkInRepository.findByIdForUpdate(checkInId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Check-in not found with ID: " + checkInId
                ));

        if (checkIn.getStatus() != CheckInStatus.PENDING_PAYMENT) {
            throw new BusinessRuleException("Payment can only be recorded for a pending check-in.");
        }

        if (depositRepository.existsByCheckInId(checkInId)) {
            throw new BusinessRuleException("Deposit and first rent have already been recorded.");
        }

        RoomAllocation allocation = checkIn.getAllocation();
        Bed bed = bedRepository.findByIdForUpdate(allocation.getBed().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Allocated bed was not found."));

        if (allocation.getStatus() != AllocationStatus.RESERVED || bed.getStatus() != BedStatus.RESERVED) {
            throw new BusinessRuleException("The allocated bed is no longer reserved for this tenant.");
        }

        Deposit deposit = new Deposit(
                checkIn,
                request.depositAmount(),
                request.firstRentAmount(),
                request.paymentMethod(),
                cleanOptionalText(request.paymentReference()),
                accountantUsername
        );

        checkIn.activate();
        allocation.markCheckedIn();
        bed.changeStatus(BedStatus.OCCUPIED);

        return CheckInResponse.from(checkIn, depositRepository.save(deposit));
    }

    public List<CheckInResponse> findAll(CheckInStatus status) {
        List<CheckIn> checkIns = status == null
                ? checkInRepository.findAllByOrderByCreatedAtDesc()
                : checkInRepository.findByStatusOrderByCreatedAtDesc(status);

        return checkIns.stream().map(this::toResponse).toList();
    }

    public List<CheckInResponse> findMine(String username) {
        return checkInRepository
                .findByAllocationApplicationTenantProfileUserAccountUsernameIgnoreCaseOrderByCreatedAtDesc(username)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CheckInResponse toResponse(CheckIn checkIn) {
        Deposit deposit = depositRepository.findByCheckInId(checkIn.getId()).orElse(null);
        return CheckInResponse.from(checkIn, deposit);
    }

    private String cleanOptionalText(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
