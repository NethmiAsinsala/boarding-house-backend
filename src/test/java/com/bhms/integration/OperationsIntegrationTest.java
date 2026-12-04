package com.bhms.integration;

import com.bhms.entity.AccommodationApplication;
import com.bhms.entity.Bed;
import com.bhms.entity.Room;
import com.bhms.entity.RoomAllocation;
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
import com.bhms.repository.CheckInRepository;
import com.bhms.repository.DepositRepository;
import com.bhms.repository.RateSettingRepository;
import com.bhms.repository.RoomAllocationRepository;
import com.bhms.repository.RoomRepository;
import com.bhms.repository.TenantProfileRepository;
import com.bhms.repository.UserAccountRepository;
import com.bhms.repository.UtilityReadingRepository;
import com.bhms.dto.RegisterTenantRequest;
import com.bhms.service.TenantService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OperationsIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private DepositRepository depositRepository;
    @Autowired private CheckInRepository checkInRepository;
    @Autowired private RoomAllocationRepository allocationRepository;
    @Autowired private AccommodationApplicationRepository applicationRepository;
    @Autowired private TenantProfileRepository tenantProfileRepository;
    @Autowired private UtilityReadingRepository utilityReadingRepository;
    @Autowired private BedRepository bedRepository;
    @Autowired private RoomRepository roomRepository;
    @Autowired private RateSettingRepository rateRepository;
    @Autowired private UserAccountRepository userAccountRepository;
    @Autowired private TenantService tenantService;
    @Autowired private PasswordEncoder passwordEncoder;

    private TenantProfile tenant;

    @BeforeEach
    void setUp() {
        cleanDatabase();
        createStaff("owner", "OwnerPassword123", RoleName.OWNER);
        createStaff("warden", "WardenPassword123", RoleName.WARDEN);
        createStaff("accountant", "AccountantPassword123", RoleName.ACCOUNTANT);
        tenant = registerTenant();
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    @Test
    void wardenStartsCheckInAndAccountantCompletesPayment() throws Exception {
        RoomAllocation allocation = createReservedAllocation("A-01");
        long checkInId = startCheckIn(allocation);

        mockMvc.perform(post("/api/check-ins/{checkInId}/financial-record", checkInId)
                        .with(httpBasic("accountant", "AccountantPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "depositAmount": 30000.00,
                                  "firstRentAmount": 15000.00,
                                  "paymentMethod": "CASH",
                                  "paymentReference": "CASH-001"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.deposit.status").value("HELD"));

        org.assertj.core.api.Assertions.assertThat(
                bedRepository.findById(allocation.getBed().getId()).orElseThrow().getStatus()
        ).isEqualTo(BedStatus.OCCUPIED);
    }

    @Test
    void tenantCanViewOwnCheckInAndDeposit() throws Exception {
        RoomAllocation allocation = createReservedAllocation("A-02");
        long checkInId = startCheckIn(allocation);
        recordPayment(checkInId);

        mockMvc.perform(get("/api/check-ins/me")
                        .with(httpBasic("tenant1", "TenantPassword123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("A-02"))
                .andExpect(jsonPath("$[0].deposit.depositAmount").value(30000.00));
    }

    @Test
    void wardenCannotRecordDepositAndFirstRent() throws Exception {
        RoomAllocation allocation = createReservedAllocation("A-03");
        long checkInId = startCheckIn(allocation);

        mockMvc.perform(post("/api/check-ins/{checkInId}/financial-record", checkInId)
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    void accountantProposesRateAndOwnerApprovesIt() throws Exception {
        MvcResult proposed = mockMvc.perform(post("/api/rates")
                        .with(httpBasic("accountant", "AccountantPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rateType": "ELECTRICITY_PER_UNIT",
                                  "amount": 65.00,
                                  "effectiveFrom": "2026-12-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"))
                .andReturn();

        long rateId = objectMapper.readTree(proposed.getResponse().getContentAsString()).get("id").asLong();
        mockMvc.perform(patch("/api/rates/{rateId}/decision", rateId)
                        .with(httpBasic("owner", "OwnerPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"decision": "APPROVED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void accountantCannotApproveRateChange() throws Exception {
        mockMvc.perform(patch("/api/rates/1/decision")
                        .with(httpBasic("accountant", "AccountantPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\": \"APPROVED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void utilityConsumptionUsesPreviousReadingAndRejectsLowerValue() throws Exception {
        Room room = createRoom("U-01");
        recordUtility(room.getId(), "2026-11", "100.000")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unitsConsumed").value(0.000));

        recordUtility(room.getId(), "2026-12", "130.000")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unitsConsumed").value(30.000));

        recordUtility(room.getId(), "2027-01", "120.000")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Meter reading cannot be lower than the previous reading: 130.000"
                ));
    }

    @Test
    void accountantCanViewButCannotEnterUtilityReadings() throws Exception {
        Room room = createRoom("U-02");

        mockMvc.perform(get("/api/utility-readings")
                        .with(httpBasic("accountant", "AccountantPassword123")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/utility-readings")
                        .with(httpBasic("accountant", "AccountantPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(utilityJson(room.getId(), "2026-12", "100.000")))
                .andExpect(status().isForbidden());
    }

    private long startCheckIn(RoomAllocation allocation) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/check-ins/allocations/{id}", allocation.getId())
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"checkInDate\": \"%s\"}".formatted(LocalDate.now())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private void recordPayment(long checkInId) throws Exception {
        mockMvc.perform(post("/api/check-ins/{id}/financial-record", checkInId)
                        .with(httpBasic("accountant", "AccountantPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentJson()))
                .andExpect(status().isOk());
    }

    private String paymentJson() {
        return """
                {
                  "depositAmount": 30000.00,
                  "firstRentAmount": 15000.00,
                  "paymentMethod": "CASH"
                }
                """;
    }

    private org.springframework.test.web.servlet.ResultActions recordUtility(
            Long roomId, String month, String reading
    ) throws Exception {
        return mockMvc.perform(post("/api/utility-readings")
                .with(httpBasic("warden", "WardenPassword123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(utilityJson(roomId, month, reading)));
    }

    private String utilityJson(Long roomId, String month, String reading) {
        return """
                {
                  "roomId": %d,
                  "utilityType": "ELECTRICITY",
                  "billingMonth": "%s",
                  "meterReading": %s
                }
                """.formatted(roomId, month, reading);
    }

    private RoomAllocation createReservedAllocation(String roomNumber) {
        AccommodationApplication application = new AccommodationApplication(
                tenant, RoomType.SHARED, 1, LocalDate.now().plusDays(10), null
        );
        application.recordDecision(ApplicationStatus.APPROVED, "Approved", "warden");
        application.markAllocated();
        applicationRepository.save(application);

        Room room = createRoom(roomNumber);
        Bed bed = new Bed(room, "B-01");
        bed.changeStatus(BedStatus.RESERVED);
        bedRepository.save(bed);

        return allocationRepository.save(new RoomAllocation(application, bed, "warden"));
    }

    private Room createRoom(String roomNumber) {
        return roomRepository.save(new Room(
                roomNumber, 1, GenderDesignation.FEMALE, RoomType.SHARED,
                new BigDecimal("15000.00")
        ));
    }

    private TenantProfile registerTenant() {
        tenantService.registerTenant(new RegisterTenantRequest(
                "tenant1", "TenantPassword123", "Test Tenant", "200012345678",
                "0771234567", "tenant1@example.com", LocalDate.of(2000, 1, 15),
                Gender.FEMALE, "Colombo", "Emergency Contact", "0711234567"
        ));
        return tenantProfileRepository.findByUserAccountUsernameIgnoreCase("tenant1").orElseThrow();
    }

    private void createStaff(String username, String password, RoleName role) {
        userAccountRepository.save(new UserAccount(
                username, passwordEncoder.encode(password), username, role, true
        ));
    }

    private void cleanDatabase() {
        depositRepository.deleteAll();
        checkInRepository.deleteAll();
        allocationRepository.deleteAll();
        applicationRepository.deleteAll();
        tenantProfileRepository.deleteAll();
        utilityReadingRepository.deleteAll();
        bedRepository.deleteAll();
        roomRepository.deleteAll();
        rateRepository.deleteAll();
        userAccountRepository.deleteAll();
    }
}
