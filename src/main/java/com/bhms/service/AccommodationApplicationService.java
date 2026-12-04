package com.bhms.service;

import com.bhms.dto.ApplicationDecisionRequest;
import com.bhms.dto.ApplicationResponse;
import com.bhms.dto.SubmitApplicationRequest;
import com.bhms.entity.AccommodationApplication;
import com.bhms.entity.TenantProfile;
import com.bhms.enums.ApplicationStatus;
import com.bhms.exception.BusinessRuleException;
import com.bhms.exception.ResourceNotFoundException;
import com.bhms.repository.AccommodationApplicationRepository;
import com.bhms.service.TenantService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccommodationApplicationService {

    private static final List<ApplicationStatus> ACTIVE_STATUSES = List.of(
            ApplicationStatus.SUBMITTED,
            ApplicationStatus.APPROVED,
            ApplicationStatus.ALLOCATED
    );

    private final AccommodationApplicationRepository applicationRepository;
    private final TenantService tenantService;

    public AccommodationApplicationService(
            AccommodationApplicationRepository applicationRepository,
            TenantService tenantService
    ) {
        this.applicationRepository = applicationRepository;
        this.tenantService = tenantService;
    }

    @Transactional
    public ApplicationResponse submitApplication(
            String username,
            SubmitApplicationRequest request
    ) {
        TenantProfile tenant = tenantService.findProfileByUsername(username);

        boolean alreadyHasActiveApplication = applicationRepository
                .existsByTenantProfileIdAndStatusIn(tenant.getId(), ACTIVE_STATUSES);

        if (alreadyHasActiveApplication) {
            throw new BusinessRuleException(
                    "You already have an active accommodation application."
            );
        }

        AccommodationApplication application = new AccommodationApplication(
                tenant,
                request.preferredRoomType(),
                request.preferredFloor(),
                request.intendedCheckInDate(),
                cleanOptionalText(request.notes())
        );

        return ApplicationResponse.from(applicationRepository.save(application));
    }

    public List<ApplicationResponse> findMyApplications(String username) {
        return applicationRepository
                .findByTenantProfileUserAccountUsernameIgnoreCaseOrderBySubmittedAtDesc(username)
                .stream()
                .map(ApplicationResponse::from)
                .toList();
    }

    public List<ApplicationResponse> findAllApplications(ApplicationStatus status) {
        List<AccommodationApplication> applications = status == null
                ? applicationRepository.findAllByOrderBySubmittedAtDesc()
                : applicationRepository.findByStatusOrderBySubmittedAtDesc(status);

        return applications.stream()
                .map(ApplicationResponse::from)
                .toList();
    }

    @Transactional
    public ApplicationResponse recordDecision(
            Long applicationId,
            ApplicationDecisionRequest request,
            String reviewerUsername
    ) {
        AccommodationApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Accommodation application not found with ID: " + applicationId
                ));

        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new BusinessRuleException(
                    "Only a submitted application can be approved or rejected."
            );
        }

        if (request.decision() != ApplicationStatus.APPROVED
                && request.decision() != ApplicationStatus.REJECTED) {
            throw new BusinessRuleException("Decision must be APPROVED or REJECTED.");
        }

        String reviewNote = cleanOptionalText(request.reviewNote());
        if (request.decision() == ApplicationStatus.REJECTED && reviewNote == null) {
            throw new BusinessRuleException("A review note is required when rejecting an application.");
        }

        application.recordDecision(request.decision(), reviewNote, reviewerUsername);
        return ApplicationResponse.from(application);
    }

    private String cleanOptionalText(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }
}
