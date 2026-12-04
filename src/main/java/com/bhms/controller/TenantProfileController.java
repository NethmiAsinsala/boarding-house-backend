package com.bhms.controller;

import com.bhms.dto.TenantProfileResponse;
import com.bhms.dto.UpdateTenantProfileRequest;
import com.bhms.service.TenantService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenants")
public class TenantProfileController {

    private final TenantService tenantService;

    public TenantProfileController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping
    public List<TenantProfileResponse> findAllTenants() {
        return tenantService.findAllTenants();
    }

    @GetMapping("/me")
    public TenantProfileResponse findMyProfile(Authentication authentication) {
        return tenantService.findMyProfile(authentication.getName());
    }

    @PutMapping("/me")
    public TenantProfileResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateTenantProfileRequest request
    ) {
        return tenantService.updateMyProfile(authentication.getName(), request);
    }
}
