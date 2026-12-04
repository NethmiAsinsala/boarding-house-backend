package com.bhms.service;

import com.bhms.dto.CreateRateRequest;
import com.bhms.dto.RateDecisionRequest;
import com.bhms.dto.RateResponse;
import com.bhms.entity.RateSetting;
import com.bhms.enums.RateStatus;
import com.bhms.enums.RateType;
import com.bhms.exception.BusinessRuleException;
import com.bhms.exception.ResourceNotFoundException;
import com.bhms.repository.RateSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RateService {

    private final RateSettingRepository rateRepository;

    public RateService(RateSettingRepository rateRepository) {
        this.rateRepository = rateRepository;
    }

    @Transactional
    public RateResponse proposeRate(CreateRateRequest request, String username) {
        if (rateRepository.existsByRateTypeAndStatus(request.rateType(), RateStatus.PENDING_APPROVAL)) {
            throw new BusinessRuleException(
                    "A rate change is already waiting for approval for: " + request.rateType()
            );
        }

        RateSetting rate = new RateSetting(
                request.rateType(), request.amount(), request.effectiveFrom(), username
        );
        return RateResponse.from(rateRepository.save(rate));
    }

    @Transactional
    public RateResponse reviewRate(
            Long rateId,
            RateDecisionRequest request,
            String ownerUsername
    ) {
        RateSetting rate = rateRepository.findById(rateId)
                .orElseThrow(() -> new ResourceNotFoundException("Rate not found with ID: " + rateId));

        if (rate.getStatus() != RateStatus.PENDING_APPROVAL) {
            throw new BusinessRuleException("Only a pending rate change can be reviewed.");
        }

        if (request.decision() == RateStatus.APPROVED) {
            rate.approve(ownerUsername);
        } else if (request.decision() == RateStatus.REJECTED) {
            if (request.reason() == null || request.reason().isBlank()) {
                throw new BusinessRuleException("A reason is required when rejecting a rate change.");
            }
            rate.reject(ownerUsername, request.reason().trim());
        } else {
            throw new BusinessRuleException("Decision must be APPROVED or REJECTED.");
        }

        return RateResponse.from(rate);
    }

    public List<RateResponse> findRates(RateType type, RateStatus status) {
        List<RateSetting> rates;
        if (type != null && status != null) {
            rates = rateRepository.findByRateTypeAndStatusOrderByRequestedAtDesc(type, status);
        } else if (type != null) {
            rates = rateRepository.findByRateTypeOrderByRequestedAtDesc(type);
        } else if (status != null) {
            rates = rateRepository.findByStatusOrderByRequestedAtDesc(status);
        } else {
            rates = rateRepository.findAllByOrderByRequestedAtDesc();
        }
        return rates.stream().map(RateResponse::from).toList();
    }

    public RateResponse findActiveRate(RateType type, LocalDate onDate) {
        LocalDate effectiveDate = onDate == null ? LocalDate.now() : onDate;
        RateSetting rate = rateRepository
                .findFirstByRateTypeAndStatusAndEffectiveFromLessThanEqualOrderByEffectiveFromDesc(
                        type, RateStatus.APPROVED, effectiveDate
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No approved rate was found for " + type + " on " + effectiveDate
                ));
        return RateResponse.from(rate);
    }
}
