package com.bhms.tenant;

import com.bhms.common.DuplicateResourceException;
import com.bhms.common.ResourceNotFoundException;
import com.bhms.user.DuplicateUsernameException;
import com.bhms.user.RoleName;
import com.bhms.user.UserAccount;
import com.bhms.user.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TenantService {

    private final TenantProfileRepository tenantProfileRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public TenantService(
            TenantProfileRepository tenantProfileRepository,
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.tenantProfileRepository = tenantProfileRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public TenantProfileResponse registerTenant(RegisterTenantRequest request) {
        String username = request.username().trim().toLowerCase();
        String nationalId = request.nationalId().trim().toUpperCase();

        if (userAccountRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateUsernameException(username);
        }

        if (tenantProfileRepository.existsByNationalIdIgnoreCase(nationalId)) {
            throw new DuplicateResourceException("National ID is already registered: " + nationalId);
        }

        UserAccount userAccount = new UserAccount(
                username,
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                RoleName.TENANT,
                true
        );
        UserAccount savedUser = userAccountRepository.save(userAccount);

        TenantProfile tenantProfile = new TenantProfile(
                savedUser,
                nationalId,
                request.phoneNumber().trim(),
                request.email().trim().toLowerCase(),
                request.dateOfBirth(),
                request.gender(),
                request.address().trim(),
                request.emergencyContactName().trim(),
                request.emergencyContactPhone().trim()
        );

        return TenantProfileResponse.from(tenantProfileRepository.save(tenantProfile));
    }

    public TenantProfileResponse findMyProfile(String username) {
        return TenantProfileResponse.from(findProfileByUsername(username));
    }

    public List<TenantProfileResponse> findAllTenants() {
        return tenantProfileRepository.findAllByOrderByUserAccountFullNameAsc().stream()
                .map(TenantProfileResponse::from)
                .toList();
    }

    @Transactional
    public TenantProfileResponse updateMyProfile(
            String username,
            UpdateTenantProfileRequest request
    ) {
        TenantProfile profile = findProfileByUsername(username);

        profile.updateContactDetails(
                request.phoneNumber().trim(),
                request.email().trim().toLowerCase(),
                request.address().trim(),
                request.emergencyContactName().trim(),
                request.emergencyContactPhone().trim()
        );

        return TenantProfileResponse.from(profile);
    }

    public TenantProfile findProfileByUsername(String username) {
        return tenantProfileRepository.findByUserAccountUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tenant profile was not found for username: " + username
                ));
    }
}
