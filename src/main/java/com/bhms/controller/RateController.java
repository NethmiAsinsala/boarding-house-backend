package com.bhms.controller;

import com.bhms.dto.CreateRateRequest;
import com.bhms.dto.RateDecisionRequest;
import com.bhms.dto.RateResponse;
import com.bhms.enums.RateStatus;
import com.bhms.enums.RateType;
import com.bhms.service.RateService;
import jakarta.validation.Valid;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rates")
public class RateController {

    private final RateService rateService;

    public RateController(RateService rateService) {
        this.rateService = rateService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RateResponse proposeRate(
            @Valid @RequestBody CreateRateRequest request,
            Authentication authentication
    ) {
        return rateService.proposeRate(request, authentication.getName());
    }

    @PatchMapping("/{rateId}/decision")
    public RateResponse reviewRate(
            @PathVariable Long rateId,
            @Valid @RequestBody RateDecisionRequest request,
            Authentication authentication
    ) {
        return rateService.reviewRate(rateId, request, authentication.getName());
    }

    @GetMapping
    public List<RateResponse> findRates(
            @RequestParam(required = false) RateType type,
            @RequestParam(required = false) RateStatus status
    ) {
        return rateService.findRates(type, status);
    }

    @GetMapping("/active/{rateType}")
    public RateResponse findActiveRate(
            @PathVariable RateType rateType,
            @RequestParam(required = false) LocalDate onDate
    ) {
        return rateService.findActiveRate(rateType, onDate);
    }
}
