package com.bhms.integration;

import com.bhms.entity.UserAccount;
import com.bhms.enums.RoleName;
import com.bhms.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userAccountRepository.deleteAll();

        userAccountRepository.save(new UserAccount(
                "owner",
                passwordEncoder.encode("OwnerPassword123"),
                "Test Owner",
                RoleName.OWNER,
                true
        ));

        userAccountRepository.save(new UserAccount(
                "warden",
                passwordEncoder.encode("WardenPassword123"),
                "Test Warden",
                RoleName.WARDEN,
                true
        ));
    }

    @Test
    void statusEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("running"));
    }

    @Test
    void openApiDocumentationIsPublic() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title")
                        .value("Boarding House Management System API"));
    }

    @Test
    void swaggerUserInterfaceIsPublic() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void ownerCanListUserAccounts() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .with(httpBasic("owner", "OwnerPassword123")))
                .andExpect(status().isOk());
    }

    @Test
    void wardenCannotListUserAccounts() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .with(httpBasic("warden", "WardenPassword123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerCanCreateAUserAccount() throws Exception {
        String requestBody = """
                {
                  "username": "New.Warden",
                  "password": "StrongPassword123",
                  "fullName": "New Warden",
                  "role": "WARDEN"
                }
                """;

        mockMvc.perform(post("/api/admin/users")
                        .with(httpBasic("owner", "OwnerPassword123"))
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                .andExpect(jsonPath("$.username").value("new.warden"))
                .andExpect(jsonPath("$.role").value("WARDEN"))
                .andExpect(jsonPath("$.active").value(true));
    }
}
