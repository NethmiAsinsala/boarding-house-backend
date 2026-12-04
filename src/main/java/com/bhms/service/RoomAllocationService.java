package com.bhms.service;

import com.bhms.dto.AllocationResponse;
import com.bhms.dto.BedSuggestionResponse;
import com.bhms.entity.AccommodationApplication;
import com.bhms.entity.Bed;
import com.bhms.entity.RoomAllocation;
import com.bhms.enums.ApplicationStatus;
import com.bhms.enums.BedStatus;
import com.bhms.enums.Gender;
import com.bhms.exception.BusinessRuleException;
import com.bhms.exception.ResourceNotFoundException;
import com.bhms.repository.AccommodationApplicationRepository;
import com.bhms.repository.BedRepository;
import com.bhms.repository.RoomAllocationRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RoomAllocationService {

    private static final List<BedStatus> OCCUPIED_STATUSES = List.of(
            BedStatus.RESERVED,
            BedStatus.OCCUPIED
    );

    private final RoomAllocationRepository allocationRepository;
    private final AccommodationApplicationRepository applicationRepository;
    private final BedRepository bedRepository;

    public RoomAllocationService(
            RoomAllocationRepository allocationRepository,
            AccommodationApplicationRepository applicationRepository,
            BedRepository bedRepository
    ) {
        this.allocationRepository = allocationRepository;
        this.applicationRepository = applicationRepository;
        this.bedRepository = bedRepository;
    }

    public BedSuggestionResponse suggestBed(Long applicationId) {
        AccommodationApplication application = findApprovedApplication(applicationId);

        Bed suggestedBed = bedRepository.findByStatusAndRoomActiveTrue(BedStatus.AVAILABLE)
                .stream()
                .filter(bed -> genderMatches(application, bed))
                .filter(bed -> bed.getRoom().getRoomType() == application.getPreferredRoomType())
                .min(suggestionComparator(application))
                .orElseThrow(() -> new BusinessRuleException(
                        "No available bed matches the tenant's gender and preferred room type."
                ));

        return toSuggestion(application, suggestedBed);
    }

    @Transactional
    public AllocationResponse confirmAllocation(
            Long applicationId,
            Long bedId,
            String confirmerUsername
    ) {
        AccommodationApplication application = findApprovedApplicationForUpdate(applicationId);

        if (allocationRepository.existsByApplicationId(applicationId)) {
            throw new BusinessRuleException("This application already has an allocation.");
        }

        // Locking prevents two wardens from reserving the same bed at the same time.
        Bed bed = bedRepository.findByIdForUpdate(bedId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found with ID: " + bedId));

        validateSelectedBed(application, bed);

        bed.changeStatus(BedStatus.RESERVED);
        application.markAllocated();

        RoomAllocation allocation = new RoomAllocation(application, bed, confirmerUsername);
        return AllocationResponse.from(allocationRepository.save(allocation));
    }

    public List<AllocationResponse> findAllAllocations() {
        return allocationRepository.findAllByOrderByReservedAtDesc().stream()
                .map(AllocationResponse::from)
                .toList();
    }

    public List<AllocationResponse> findMyAllocations(String username) {
        return allocationRepository
                .findByApplicationTenantProfileUserAccountUsernameIgnoreCaseOrderByReservedAtDesc(username)
                .stream()
                .map(AllocationResponse::from)
                .toList();
    }

    private AccommodationApplication findApprovedApplication(Long applicationId) {
        AccommodationApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Accommodation application not found with ID: " + applicationId
                ));

        if (application.getStatus() != ApplicationStatus.APPROVED) {
            throw new BusinessRuleException(
                    "A bed can only be allocated to an approved application."
            );
        }

        return application;
    }

    private AccommodationApplication findApprovedApplicationForUpdate(Long applicationId) {
        AccommodationApplication application = applicationRepository
                .findByIdForUpdate(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Accommodation application not found with ID: " + applicationId
                ));

        if (application.getStatus() != ApplicationStatus.APPROVED) {
            throw new BusinessRuleException(
                    "A bed can only be allocated to an approved application."
            );
        }

        return application;
    }

    private void validateSelectedBed(AccommodationApplication application, Bed bed) {
        if (!bed.getRoom().isActive()) {
            throw new BusinessRuleException("The selected bed belongs to an inactive room.");
        }

        if (bed.getStatus() != BedStatus.AVAILABLE) {
            throw new BusinessRuleException("The selected bed is no longer available.");
        }

        if (!genderMatches(application, bed)) {
            throw new BusinessRuleException(
                    "The selected room does not match the tenant's gender."
            );
        }

        if (bed.getRoom().getRoomType() != application.getPreferredRoomType()) {
            throw new BusinessRuleException(
                    "The selected room does not match the preferred room type."
            );
        }
    }

    private boolean genderMatches(AccommodationApplication application, Bed bed) {
        Gender tenantGender = application.getTenantProfile().getGender();
        return bed.getRoom().getGenderDesignation().name().equals(tenantGender.name());
    }

    private Comparator<Bed> suggestionComparator(AccommodationApplication application) {
        return Comparator
                .comparing((Bed bed) -> !preferredFloorMatches(application, bed))
                .thenComparing((Bed bed) -> !isPartlyOccupied(bed))
                .thenComparing(
                        (Bed bed) -> currentOccupants(bed),
                        Comparator.reverseOrder()
                )
                .thenComparing(bed -> bed.getRoom().getRoomNumber())
                .thenComparing(Bed::getBedNumber);
    }

    private boolean preferredFloorMatches(AccommodationApplication application, Bed bed) {
        return application.getPreferredFloor() == null
                || application.getPreferredFloor() == bed.getRoom().getFloor();
    }

    private boolean isPartlyOccupied(Bed bed) {
        return currentOccupants(bed) > 0;
    }

    private int currentOccupants(Bed bed) {
        return (int) bedRepository.countByRoomIdAndStatusIn(
                bed.getRoom().getId(),
                OCCUPIED_STATUSES
        );
    }

    private BedSuggestionResponse toSuggestion(
            AccommodationApplication application,
            Bed bed
    ) {
        boolean floorMatched = preferredFloorMatches(application, bed);
        int occupants = currentOccupants(bed);

        String reason = occupants > 0
                ? "Matches gender and room type; partly occupied room prioritized."
                : "Matches gender and room type; available room selected.";

        if (floorMatched && application.getPreferredFloor() != null) {
            reason = reason + " Preferred floor matched.";
        }

        return new BedSuggestionResponse(
                application.getId(),
                bed.getId(),
                bed.getBedNumber(),
                bed.getRoom().getId(),
                bed.getRoom().getRoomNumber(),
                bed.getRoom().getFloor(),
                bed.getRoom().getGenderDesignation(),
                bed.getRoom().getRoomType(),
                floorMatched,
                occupants,
                reason
        );
    }
}
