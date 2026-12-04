package com.bhms.controller;

import com.bhms.dto.CheckInResponse;
import com.bhms.dto.RecordCheckInPaymentRequest;
import com.bhms.dto.StartCheckInRequest;
import com.bhms.enums.CheckInStatus;
import com.bhms.service.CheckInService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/check-ins")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/allocations/{allocationId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckInResponse startCheckIn(
            @PathVariable Long allocationId,
            @Valid @RequestBody StartCheckInRequest request,
            Authentication authentication
    ) {
        return checkInService.startCheckIn(allocationId, request, authentication.getName());
    }

    @PostMapping("/{checkInId}/financial-record")
    public CheckInResponse recordPayment(
            @PathVariable Long checkInId,
            @Valid @RequestBody RecordCheckInPaymentRequest request,
            Authentication authentication
    ) {
        return checkInService.recordPayment(checkInId, request, authentication.getName());
    }

    @GetMapping
    public List<CheckInResponse> findAll(
            @RequestParam(required = false) CheckInStatus status
    ) {
        return checkInService.findAll(status);
    }

    @GetMapping("/me")
    public List<CheckInResponse> findMine(Authentication authentication) {
        return checkInService.findMine(authentication.getName());
    }
}
