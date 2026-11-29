
package com.klef.ms.sdp.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.klef.ms.sdp.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    // 1. CREATE USER
    @Test
    void testCreateUser() throws Exception {

        String userJson = """
                {
                    "name": "Integration User",
                    "email": "integration@gmail.com",
                    "password": "Test@123",
                    "contact": "9876543210",
                    "role": "USER"
                }
                """;

        mockMvc.perform(post("/user/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andExpect(status().is2xxSuccessful());

        assertTrue(
                userRepository.findAll().stream()
                .anyMatch(user -> user.getEmail()
                .equals("integration@gmail.com"))
        );
    }

    // 2. GET ALL USERS
    @Test
    void testGetAllUsers() throws Exception {

        mockMvc.perform(get("/user/"))
                .andExpect(status().isOk());
    }

    // 3. DATABASE CONNECTION TEST
    @Test
    void testDatabaseConnection() {

        long count = userRepository.count();

        assertTrue(count >= 0);
    }
}
