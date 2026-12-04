package com.bhms.integration;

import com.bhms.dto.RegisterTenantRequest;
import com.bhms.entity.UserAccount;
import com.bhms.enums.Gender;
import com.bhms.enums.RoleName;
import com.bhms.repository.AccommodationApplicationRepository;
import com.bhms.repository.TenantProfileRepository;
import com.bhms.repository.UserAccountRepository;
import com.bhms.service.TenantService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccommodationApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccommodationApplicationRepository applicationRepository;

    @Autowired
    private TenantProfileRepository tenantProfileRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private TenantService tenantService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        cleanDatabase();
        createStaffUser("owner", "OwnerPassword123", RoleName.OWNER);
        createStaffUser("warden", "WardenPassword123", RoleName.WARDEN);
        createStaffUser("accountant", "AccountantPassword123", RoleName.ACCOUNTANT);
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    @Test
    void tenantRegistrationIsPublic() throws Exception {
        mockMvc.perform(post("/api/tenant-registration")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("newtenant", "200012345678")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newtenant"))
                .andExpect(jsonPath("$.nationalId").value("200012345678"));
    }

    @Test
    void tenantCanSubmitAndViewOwnApplication() throws Exception {
        registerTenant("tenant1", "200012345678");

        submitApplication("tenant1")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.preferredRoomType").value("SHARED"));

        mockMvc.perform(get("/api/applications/me")
                        .with(httpBasic("tenant1", "TenantPassword123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tenantName").value("Test Tenant"))
                .andExpect(jsonPath("$[0].status").value("SUBMITTED"));
    }

    @Test
    void wardenCanApproveSubmittedApplication() throws Exception {
        registerTenant("tenant1", "200012345678");
        MvcResult submission = submitApplication("tenant1")
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(submission.getResponse().getContentAsString());
        long applicationId = body.get("id").asLong();

        mockMvc.perform(patch("/api/applications/{applicationId}/decision", applicationId)
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APPROVED",
                                  "reviewNote": "Documents verified."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.reviewedByUsername").value("warden"));
    }

    @Test
    void tenantCannotSubmitSecondActiveApplication() throws Exception {
        registerTenant("tenant1", "200012345678");
        submitApplication("tenant1").andExpect(status().isCreated());

        submitApplication("tenant1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("You already have an active accommodation application."));
    }

    @Test
    void tenantCannotViewEveryApplicantsApplication() throws Exception {
        registerTenant("tenant1", "200012345678");

        mockMvc.perform(get("/api/applications")
                        .with(httpBasic("tenant1", "TenantPassword123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void accountantCannotReviewApplications() throws Exception {
        mockMvc.perform(get("/api/applications")
                        .with(httpBasic("accountant", "AccountantPassword123")))
                .andExpect(status().isForbidden());
    }

    private org.springframework.test.web.servlet.ResultActions submitApplication(
            String username
    ) throws Exception {
        String checkInDate = LocalDate.now().plusDays(30).toString();

        return mockMvc.perform(post("/api/applications")
                .with(httpBasic(username, "TenantPassword123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "preferredRoomType": "SHARED",
                          "preferredFloor": 1,
                          "intendedCheckInDate": "%s",
                          "notes": "Near the study area if possible."
                        }
                        """.formatted(checkInDate)));
    }

    private void registerTenant(String username, String nationalId) {
        tenantService.registerTenant(new RegisterTenantRequest(
                username,
                "TenantPassword123",
                "Test Tenant",
                nationalId,
                "0771234567",
                username + "@example.com",
                LocalDate.of(2000, 1, 15),
                Gender.FEMALE,
                "Colombo",
                "Emergency Contact",
                "0711234567"
        ));
    }

    private String registrationJson(String username, String nationalId) {
        return """
                {
                  "username": "%s",
                  "password": "TenantPassword123",
                  "fullName": "New Tenant",
                  "nationalId": "%s",
                  "phoneNumber": "0771234567",
                  "email": "%s@example.com",
                  "dateOfBirth": "2000-01-15",
                  "gender": "FEMALE",
                  "address": "Colombo",
                  "emergencyContactName": "Emergency Contact",
                  "emergencyContactPhone": "0711234567"
                }
                """.formatted(username, nationalId, username);
    }

    private void createStaffUser(String username, String password, RoleName role) {
        userAccountRepository.save(new UserAccount(
                username,
                passwordEncoder.encode(password),
                username,
                role,
                true
        ));
    }

    private void cleanDatabase() {
        applicationRepository.deleteAll();
        tenantProfileRepository.deleteAll();
        userAccountRepository.deleteAll();
    }
}
