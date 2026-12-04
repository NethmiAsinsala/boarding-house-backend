package com.bhms.controller;

import com.bhms.dto.RegisterTenantRequest;
import com.bhms.dto.TenantProfileResponse;
import com.bhms.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant-registration")
public class TenantRegistrationController {

    private final TenantService tenantService;

    public TenantRegistrationController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TenantProfileResponse registerTenant(
            @Valid @RequestBody RegisterTenantRequest request
    ) {
        return tenantService.registerTenant(request);
    }
}
