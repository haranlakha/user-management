package org.example.controller;

import org.example.entity.Admin;
import org.example.security.LoginAttemptService;
import org.example.security.SecurityConfiguration;
import org.example.utility.UserUtility;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({SecurityConfiguration.class, LoginAttemptService.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    static void createTestAdmin() {
        // Never create an account unless this is the in-memory test database
        Object url = UserUtility.getSessionFactory().getProperties().get("hibernate.connection.url");
        if (url == null || !url.toString().startsWith("jdbc:h2:mem:")) {
            throw new IllegalStateException("Tests must use the in-memory H2 database");
        }
        Admin admin = new Admin();
        admin.setUsername("test-admin");
        admin.setPassword("correct-password");
        UserUtility.createAdmin(admin);
    }

    // Each test uses its own IP address, because the counts are shared
    private ResultActions login(String password, String ip) throws Exception {
        return mockMvc.perform(post("/api/auth/login").with(csrf())
                .with(request -> {
                    request.setRemoteAddr(ip);
                    return request;
                })
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"usernameOrEmail\": \"test-admin\", \"password\": \"" + password + "\"}"));
    }

    @Test
    void sixthAttemptIsBlockedEvenWithTheCorrectPassword() throws Exception {
        for (int i = 0; i < 5; i++) {
            login("wrong-password", "10.0.1.1").andExpect(status().isUnauthorized());
        }

        login("correct-password", "10.0.1.1")
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Too many failed login attempts. Try again in 15 minutes."));
    }

    @Test
    void successfulLoginResetsTheCount() throws Exception {
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 4; i++) {
                login("wrong-password", "10.0.1.2").andExpect(status().isUnauthorized());
            }
            login("correct-password", "10.0.1.2")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.role").value("ADMIN"));
        }
    }

    private ResultActions register(String password, String confirmPassword) throws Exception {
        return mockMvc.perform(post("/api/auth/register").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Test\", \"email\": \"test@example.com\", \"age\": 30, \"password\": \""
                        + password + "\", \"confirmPassword\": \"" + confirmPassword + "\"}"));
    }

    @Test
    void passwordOver72BytesIsRejectedWithAClearMessage() throws Exception {
        // The second password has only 40 characters, but each one takes 2 bytes
        for (String password : new String[]{"a".repeat(73), "\u00e9".repeat(40)}) {
            register(password, password)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Password is too long. Please use 72 characters or fewer."));
        }
    }

    @Test
    void passwordOf72BytesIsNotTooLong() throws Exception {
        // Gets past the length check and stops at the next one
        register("a".repeat(72), "different")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Passwords do not match. Please re-enter."));
    }
}
