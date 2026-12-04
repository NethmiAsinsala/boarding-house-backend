package com.bhms.controller;

import com.bhms.dto.AllocationResponse;
import com.bhms.dto.BedSuggestionResponse;
import com.bhms.dto.ConfirmAllocationRequest;
import com.bhms.service.RoomAllocationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/allocations")
public class RoomAllocationController {

    private final RoomAllocationService allocationService;

    public RoomAllocationController(RoomAllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @GetMapping
    public List<AllocationResponse> findAllAllocations() {
        return allocationService.findAllAllocations();
    }

    @GetMapping("/me")
    public List<AllocationResponse> findMyAllocations(Authentication authentication) {
        return allocationService.findMyAllocations(authentication.getName());
    }

    @GetMapping("/applications/{applicationId}/suggestion")
    public BedSuggestionResponse suggestBed(@PathVariable Long applicationId) {
        return allocationService.suggestBed(applicationId);
    }

    @PostMapping("/applications/{applicationId}/confirm")
    @ResponseStatus(HttpStatus.CREATED)
    public AllocationResponse confirmAllocation(
            @PathVariable Long applicationId,
            @Valid @RequestBody ConfirmAllocationRequest request,
            Authentication authentication
    ) {
        return allocationService.confirmAllocation(
                applicationId,
                request.bedId(),
                authentication.getName()
        );
    }
}
