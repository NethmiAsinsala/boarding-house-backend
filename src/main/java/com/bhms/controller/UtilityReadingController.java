package com.bhms.controller;

import com.bhms.dto.CreateUtilityReadingRequest;
import com.bhms.dto.UtilityReadingResponse;
import com.bhms.enums.UtilityType;
import com.bhms.service.UtilityReadingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/utility-readings")
public class UtilityReadingController {

    private final UtilityReadingService readingService;

    public UtilityReadingController(UtilityReadingService readingService) {
        this.readingService = readingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilityReadingResponse recordReading(
            @Valid @RequestBody CreateUtilityReadingRequest request,
            Authentication authentication
    ) {
        return readingService.recordReading(request, authentication.getName());
    }

    @GetMapping
    public List<UtilityReadingResponse> findReadings(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) UtilityType type
    ) {
        return readingService.findReadings(roomId, type);
    }
}
