package com.bhms.integration;

import com.bhms.dto.RegisterTenantRequest;
import com.bhms.entity.AccommodationApplication;
import com.bhms.entity.Bed;
import com.bhms.entity.Room;
import com.bhms.entity.TenantProfile;
import com.bhms.entity.UserAccount;
import com.bhms.enums.ApplicationStatus;
import com.bhms.enums.BedStatus;
import com.bhms.enums.Gender;
import com.bhms.enums.GenderDesignation;
import com.bhms.enums.RoleName;
import com.bhms.enums.RoomType;
import com.bhms.repository.AccommodationApplicationRepository;
import com.bhms.repository.BedRepository;
import com.bhms.repository.RoomAllocationRepository;
import com.bhms.repository.RoomRepository;
import com.bhms.repository.TenantProfileRepository;
import com.bhms.repository.UserAccountRepository;
import com.bhms.service.TenantService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoomAllocationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoomAllocationRepository allocationRepository;

    @Autowired
    private AccommodationApplicationRepository applicationRepository;

    @Autowired
    private TenantProfileRepository tenantProfileRepository;

    @Autowired
    private BedRepository bedRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private TenantService tenantService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private TenantProfile tenant;

    @BeforeEach
    void setUp() {
        cleanDatabase();
        createStaffUser("owner", "OwnerPassword123", RoleName.OWNER);
        createStaffUser("warden", "WardenPassword123", RoleName.WARDEN);
        createStaffUser("accountant", "AccountantPassword123", RoleName.ACCOUNTANT);
        tenant = registerTenant();
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    @Test
    void suggestionFillsPartlyOccupiedRoomFirst() throws Exception {
        AccommodationApplication application = createApprovedApplication();

        Room partlyOccupiedRoom = createRoom("A-01", 1, GenderDesignation.FEMALE);
        Bed occupiedBed = new Bed(partlyOccupiedRoom, "B-01");
        occupiedBed.changeStatus(BedStatus.OCCUPIED);
        bedRepository.save(occupiedBed);
        Bed expectedSuggestion = bedRepository.save(new Bed(partlyOccupiedRoom, "B-02"));

        Room emptyRoom = createRoom("A-02", 1, GenderDesignation.FEMALE);
        bedRepository.save(new Bed(emptyRoom, "B-01"));

        mockMvc.perform(get("/api/allocations/applications/{applicationId}/suggestion", application.getId())
                        .with(httpBasic("warden", "WardenPassword123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bedId").value(expectedSuggestion.getId()))
                .andExpect(jsonPath("$.roomNumber").value("A-01"))
                .andExpect(jsonPath("$.currentOccupants").value(1));
    }

    @Test
    void confirmingAllocationReservesBedAndUpdatesApplication() throws Exception {
        AccommodationApplication application = createApprovedApplication();
        Room room = createRoom("B-01", 1, GenderDesignation.FEMALE);
        Bed bed = bedRepository.save(new Bed(room, "B-01"));

        mockMvc.perform(post("/api/allocations/applications/{applicationId}/confirm", application.getId())
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bedId": %d
                                }
                                """.formatted(bed.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RESERVED"))
                .andExpect(jsonPath("$.confirmedByUsername").value("warden"));

        Bed updatedBed = bedRepository.findById(bed.getId()).orElseThrow();
        AccommodationApplication updatedApplication = applicationRepository
                .findById(application.getId())
                .orElseThrow();

        org.assertj.core.api.Assertions.assertThat(updatedBed.getStatus())
                .isEqualTo(BedStatus.RESERVED);
        org.assertj.core.api.Assertions.assertThat(updatedApplication.getStatus())
                .isEqualTo(ApplicationStatus.ALLOCATED);
    }

    @Test
    void tenantCanViewOwnConfirmedAllocation() throws Exception {
        AccommodationApplication application = createApprovedApplication();
        Room room = createRoom("C-01", 1, GenderDesignation.FEMALE);
        Bed bed = bedRepository.save(new Bed(room, "B-01"));
        confirmAllocation(application, bed);

        mockMvc.perform(get("/api/allocations/me")
                        .with(httpBasic("tenant1", "TenantPassword123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("C-01"))
                .andExpect(jsonPath("$[0].bedNumber").value("B-01"));
    }

    @Test
    void suggestionRejectsRoomWithDifferentGender() throws Exception {
        AccommodationApplication application = createApprovedApplication();
        Room maleRoom = createRoom("D-01", 1, GenderDesignation.MALE);
        bedRepository.save(new Bed(maleRoom, "B-01"));

        mockMvc.perform(get("/api/allocations/applications/{applicationId}/suggestion", application.getId())
                        .with(httpBasic("warden", "WardenPassword123")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "No available bed matches the tenant's gender and preferred room type."
                ));
    }

    @Test
    void unapprovedApplicationCannotReceiveSuggestion() throws Exception {
        AccommodationApplication application = new AccommodationApplication(
                tenant,
                RoomType.SHARED,
                1,
                LocalDate.now().plusDays(30),
                null
        );
        applicationRepository.save(application);

        mockMvc.perform(get("/api/allocations/applications/{applicationId}/suggestion", application.getId())
                        .with(httpBasic("warden", "WardenPassword123")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "A bed can only be allocated to an approved application."
                ));
    }

    @Test
    void accountantCannotAccessAllocations() throws Exception {
        mockMvc.perform(get("/api/allocations")
                        .with(httpBasic("accountant", "AccountantPassword123")))
                .andExpect(status().isForbidden());
    }

    private AccommodationApplication createApprovedApplication() {
        AccommodationApplication application = new AccommodationApplication(
                tenant,
                RoomType.SHARED,
                1,
                LocalDate.now().plusDays(30),
                null
        );
        application.recordDecision(ApplicationStatus.APPROVED, "Approved", "warden");
        return applicationRepository.save(application);
    }

    private Room createRoom(
            String roomNumber,
            int floor,
            GenderDesignation genderDesignation
    ) {
        return roomRepository.save(new Room(
                roomNumber,
                floor,
                genderDesignation,
                RoomType.SHARED,
                new BigDecimal("15000.00")
        ));
    }

    private void confirmAllocation(
            AccommodationApplication application,
            Bed bed
    ) throws Exception {
        MvcResult result = mockMvc.perform(post(
                        "/api/allocations/applications/{applicationId}/confirm",
                        application.getId()
                )
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bedId": %d
                                }
                                """.formatted(bed.getId())))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        org.assertj.core.api.Assertions.assertThat(response.get("id").asLong()).isPositive();
    }

    private TenantProfile registerTenant() {
        tenantService.registerTenant(new RegisterTenantRequest(
                "tenant1",
                "TenantPassword123",
                "Test Tenant",
                "200012345678",
                "0771234567",
                "tenant1@example.com",
                LocalDate.of(2000, 1, 15),
                Gender.FEMALE,
                "Colombo",
                "Emergency Contact",
                "0711234567"
        ));

        return tenantProfileRepository
                .findByUserAccountUsernameIgnoreCase("tenant1")
                .orElseThrow();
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
        allocationRepository.deleteAll();
        applicationRepository.deleteAll();
        tenantProfileRepository.deleteAll();
        bedRepository.deleteAll();
        roomRepository.deleteAll();
        userAccountRepository.deleteAll();
    }
}
