package com.bhms.integration;

import com.bhms.entity.Bed;
import com.bhms.entity.Room;
import com.bhms.entity.UserAccount;
import com.bhms.enums.BedStatus;
import com.bhms.enums.GenderDesignation;
import com.bhms.enums.RoleName;
import com.bhms.enums.RoomType;
import com.bhms.repository.BedRepository;
import com.bhms.repository.RoomRepository;
import com.bhms.repository.UserAccountRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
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
class RoomIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BedRepository bedRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        bedRepository.deleteAll();
        roomRepository.deleteAll();
        userAccountRepository.deleteAll();

        createUser("owner", "OwnerPassword123", RoleName.OWNER);
        createUser("warden", "WardenPassword123", RoleName.WARDEN);
        createUser("accountant", "AccountantPassword123", RoleName.ACCOUNTANT);
    }

    @Test
    void wardenCanCreateRoomAndAddBed() throws Exception {
        Long roomId = createRoomAsWarden("A-01");

        mockMvc.perform(post("/api/rooms/{roomId}/beds", roomId)
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bedNumber": "B-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bedNumber").value("B-01"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        mockMvc.perform(get("/api/rooms/{roomId}", roomId)
                        .with(httpBasic("warden", "WardenPassword123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBeds").value(1))
                .andExpect(jsonPath("$.availableBeds").value(1));
    }

    @Test
    void ownerCanViewRooms() throws Exception {
        createRoomAsWarden("A-02");

        mockMvc.perform(get("/api/rooms")
                        .with(httpBasic("owner", "OwnerPassword123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("A-02"));
    }

    @Test
    void accountantCannotManageRooms() throws Exception {
        mockMvc.perform(get("/api/rooms")
                        .with(httpBasic("accountant", "AccountantPassword123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void roomWithOccupiedBedCannotBeDeactivated() throws Exception {
        Room room = roomRepository.save(new Room(
                "B-01",
                1,
                GenderDesignation.FEMALE,
                RoomType.SHARED,
                new BigDecimal("15000.00")
        ));
        Bed bed = new Bed(room, "B-01");
        bed.changeStatus(BedStatus.OCCUPIED);
        bedRepository.save(bed);

        mockMvc.perform(patch("/api/rooms/{roomId}/active-status", room.getId())
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "active": false
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("A room with a reserved or occupied bed cannot be deactivated."));
    }

    @Test
    void duplicateRoomNumberIsRejected() throws Exception {
        createRoomAsWarden("C-01");

        mockMvc.perform(post("/api/rooms")
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomRequest("c-01")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Room number already exists: C-01"));
    }

    private Long createRoomAsWarden(String roomNumber) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/rooms")
                        .with(httpBasic("warden", "WardenPassword123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomRequest(roomNumber)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomNumber").value(roomNumber.toUpperCase()))
                .andReturn();

        JsonNode responseBody = objectMapper.readTree(result.getResponse().getContentAsString());
        return responseBody.get("id").asLong();
    }

    private String roomRequest(String roomNumber) {
        return """
                {
                  "roomNumber": "%s",
                  "floor": 1,
                  "genderDesignation": "FEMALE",
                  "roomType": "SHARED",
                  "monthlyRent": 15000.00
                }
                """.formatted(roomNumber);
    }

    private void createUser(String username, String password, RoleName role) {
        userAccountRepository.save(new UserAccount(
                username,
                passwordEncoder.encode(password),
                username,
                role,
                true
        ));
    }
}
