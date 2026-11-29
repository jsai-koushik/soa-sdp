
package com.klef.ms.sdp.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.klef.ms.sdp.configuration.SecurityConfig;
import com.klef.ms.sdp.configuration.GlobalExceptionHandler;

import com.klef.ms.sdp.dto.LoginResponse;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.dto.UserResponse;

import com.klef.ms.sdp.entity.User;

import com.klef.ms.sdp.security.JwtFilter;
import com.klef.ms.sdp.service.UserService;

@WebMvcTest(UserController.class)

@Import({
    SecurityConfig.class,
    GlobalExceptionHandler.class
})

@AutoConfigureMockMvc(addFilters = false)

public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService service;

    @MockitoBean
    private JwtFilter jwtFilter;

    // Create sample user response
    private UserResponse createUser() {

        UserResponse user = new UserResponse();

        user.setId(1L);
        user.setName("Koushik");
        user.setEmail("koushik@gmail.com");
        user.setContact("9876543210");
        user.setRole("USER");

        return user;
    }

    // 1. Test Home API
    @Test
    void testHome() throws Exception {

        mockMvc.perform(get("/user/"))

                .andExpect(status().isOk())

                .andExpect(content()
                        .string("User Service Project"));
    }

    // 2. Test Add User API
    @Test
    void testAddUser() throws Exception {

        when(service.saveUser(any(User.class)))
                .thenReturn(createUser());

        mockMvc.perform(post("/user/add")

                .contentType(MediaType.APPLICATION_JSON)

                .content("""
                    {
                        "name":"Koushik",
                        "email":"koushik@gmail.com",
                        "password":"test123",
                        "contact":"9876543210",
                        "role":"USER"
                    }
                    """))

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.id").value(1))

                .andExpect(jsonPath("$.name").value("Koushik"))

                .andExpect(jsonPath("$.email")
                        .value("koushik@gmail.com"));
    }

    // 3. Test Display All Users API
    @Test
    @WithMockUser(roles = "ADMIN")
    void testDisplayAllUsers() throws Exception {

        when(service.getAllUsers())
                .thenReturn(Arrays.asList(createUser()));

        mockMvc.perform(get("/user/displayall"))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$[0].name")
                        .value("Koushik"))

                .andExpect(jsonPath("$[0].email")
                        .value("koushik@gmail.com"));
    }

    // 4. Test Display User By ID API
    @Test
    @WithMockUser(roles = "USER")
    void testDisplayUserById() throws Exception {

        when(service.getUserById(1L))
                .thenReturn(createUser());

        mockMvc.perform(get("/user/display")
                .param("id", "1"))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id").value(1))

                .andExpect(jsonPath("$.email")
                        .value("koushik@gmail.com"));
    }

    // 5. Test Display User Not Found
    @Test
    @WithMockUser(roles = "USER")
    void testDisplayUserNotFound() throws Exception {

        when(service.getUserById(99L))
                .thenReturn(null);

        mockMvc.perform(get("/user/display")
                .param("id", "99"))

                .andExpect(status().isNotFound())

                .andExpect(content()
                        .string("User ID Not Found"));
    }

    // 6. Test Update User API
    @Test
    @WithMockUser(roles = "USER")
    void testUpdateUser() throws Exception {

        when(service.updateUser(eq(1L), any(User.class)))
                .thenReturn(createUser());

        mockMvc.perform(put("/user/update/1")

                .contentType(MediaType.APPLICATION_JSON)

                .content("""
                    {
                        "name":"Koushik Updated",
                        "email":"koushik@gmail.com",
                        "password":"test123",
                        "contact":"9876543210",
                        "role":"USER"
                    }
                    """))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id").value(1));
    }

    // 7. Test Delete User API
    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteUser() throws Exception {

        doNothing().when(service).deleteUser(1L);

        mockMvc.perform(delete("/user/delete/1"))

                .andExpect(status().isOk())

                .andExpect(content()
                        .string("User deleted successfully."));
    }

    // 8. Test Display All Products API
    @Test
    @WithMockUser(roles = "USER")
    void testDisplayAllProducts() throws Exception {

        when(service.displayAllProducts())
                .thenReturn(Collections.<ProductResponse>emptyList());

        mockMvc.perform(get("/user/allproducts"))

                .andExpect(status().isOk())

                .andExpect(content().json("[]"));
    }

    // 9. Test Login API
    @Test
    void testLogin() throws Exception {

        LoginResponse response = new LoginResponse();

        response.setId(1L);
        response.setName("Koushik");
        response.setEmail("koushik@gmail.com");
        response.setRole("USER");
        response.setToken("test-jwt-token");

        when(service.userLogin(any()))
                .thenReturn(response);

        mockMvc.perform(post("/user/login")

                .contentType(MediaType.APPLICATION_JSON)

                .content("""
                    {
                        "email":"koushik@gmail.com",
                        "password":"test123"
                    }
                    """))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.token")
                        .value("test-jwt-token"))

                .andExpect(jsonPath("$.email")
                        .value("koushik@gmail.com"));
    }

    // 10. Test USER cannot delete user
    @Test
    @WithMockUser(roles = "USER")
    void testUserCannotDeleteUser() throws Exception {

        mockMvc.perform(delete("/user/delete/1"))

                .andExpect(status().isForbidden());
    }

    // 11. Test USER cannot display all users
    @Test
    @WithMockUser(roles = "USER")
    void testUserCannotDisplayAllUsers() throws Exception {

        mockMvc.perform(get("/user/displayall"))

                .andExpect(status().isForbidden());
    }
}
