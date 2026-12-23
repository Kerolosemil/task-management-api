
package com.kerolos.task_management_api.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void register_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {

        String email = "duplicate_" + UUID.randomUUID() + "@example.com";

        String request = """
                {
                    "username": "testuser",
                    "email": "%s",
                    "password": "Password123!"
                }
                """.formatted(email);

        // First registration
        mockMvc.perform(post("/api/auth/register")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk());

        // Second registration with the same email
        mockMvc.perform(post("/api/auth/register")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void login_shouldReturnUnauthorized_whenPasswordIsIncorrect() throws Exception {

        String email = "wrong_password_" + UUID.randomUUID() + "@example.com";

        // Register user
        mockMvc.perform(post("/api/auth/register")
                .contentType(APPLICATION_JSON)
                .content("""
                        {
                            "username": "testuser",
                            "email": "%s",
                            "password": "Password123!"
                        }
                        """.formatted(email)))
                .andExpect(status().isOk());

        // Login with incorrect password
        mockMvc.perform(post("/api/auth/login")
                .contentType(APPLICATION_JSON)
                .content("""
                        {
                            "email": "%s",
                            "password": "WrongPassword123!"
                        }
                        """.formatted(email)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_shouldReturnUnauthorized_whenEmailDoesNotExist() throws Exception {

        String email = "unknown_" + UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/api/auth/login")
                .contentType(APPLICATION_JSON)
                .content("""
                        {
                            "email": "%s",
                            "password": "Password123!"
                        }
                        """.formatted(email)))
                .andExpect(status().isUnauthorized());
    }
}
