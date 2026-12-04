package com.bhms.controller;

import com.bhms.dto.ApplicationDecisionRequest;
import com.bhms.dto.ApplicationResponse;
import com.bhms.dto.SubmitApplicationRequest;
import com.bhms.enums.ApplicationStatus;
import com.bhms.service.AccommodationApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class AccommodationApplicationController {

    private final AccommodationApplicationService applicationService;

    public AccommodationApplicationController(
            AccommodationApplicationService applicationService
    ) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse submitApplication(
            Authentication authentication,
            @Valid @RequestBody SubmitApplicationRequest request
    ) {
        return applicationService.submitApplication(authentication.getName(), request);
    }

    @GetMapping("/me")
    public List<ApplicationResponse> findMyApplications(Authentication authentication) {
        return applicationService.findMyApplications(authentication.getName());
    }

    @GetMapping
    public List<ApplicationResponse> findAllApplications(
            @RequestParam(required = false) ApplicationStatus status
    ) {
        return applicationService.findAllApplications(status);
    }

    @PatchMapping("/{applicationId}/decision")
    public ApplicationResponse recordDecision(
            @PathVariable Long applicationId,
            Authentication authentication,
            @Valid @RequestBody ApplicationDecisionRequest request
    ) {
        return applicationService.recordDecision(
                applicationId,
                request,
                authentication.getName()
        );
    }
}
