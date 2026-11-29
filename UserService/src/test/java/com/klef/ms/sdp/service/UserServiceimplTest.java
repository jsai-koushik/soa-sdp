
package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klef.ms.sdp.client.ProductClient;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.LoginResponse;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.Role;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.repository.UserRepository;
import com.klef.ms.sdp.security.JwtUtil;

@ExtendWith(MockitoExtension.class)
public class UserServiceimplTest {

    @Mock
    private UserRepository repo;

    @Mock
    private ProductClient productclient;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserServiceimpl service;

    private User user;

    @BeforeEach
    void setup() {

        user = new User();

        user.setId(1L);
        user.setName("Koushik");
        user.setEmail("koushik@gmail.com");
        user.setPassword("encoded123");
        user.setContact("9876543210");
        user.setRole(Role.USER);
    }

    // 1. Test user registration

    @Test
    void testSaveUser() {

        user.setPassword("password123");

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded123");

        when(repo.save(user)).thenReturn(user);

        UserResponse response = service.saveUser(user);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Koushik", response.getName());
        assertEquals("koushik@gmail.com", response.getEmail());
        assertEquals("USER", response.getRole());

        verify(repo, times(1)).save(user);
    }

    // 2. Test displaying all users

    @Test
    void testGetAllUsers() {

        when(repo.findAll())
                .thenReturn(Arrays.asList(user));

        List<UserResponse> responses = service.getAllUsers();

        assertEquals(1, responses.size());
        assertEquals("Koushik", responses.get(0).getName());

        verify(repo, times(1)).findAll();
    }

    // 3. Test displaying users when database is empty

    @Test
    void testGetAllUsersEmpty() {

        when(repo.findAll())
                .thenReturn(Collections.emptyList());

        List<UserResponse> responses = service.getAllUsers();

        assertTrue(responses.isEmpty());
    }

    // 4. Test retrieving user by valid ID

    @Test
    void testGetUserById() {

        when(repo.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response = service.getUserById(1L);

        assertNotNull(response);
        assertEquals("Koushik", response.getName());
        assertEquals(1L, response.getId());
    }

    // 5. Test retrieving user with invalid ID

    @Test
    void testGetUserByInvalidId() {

        when(repo.findById(99L))
                .thenReturn(Optional.empty());

        UserResponse response = service.getUserById(99L);

        assertNull(response);
    }

    // 6. Test updating existing user

    @Test
    void testUpdateUser() {

        User updated = new User();

        updated.setName("Sai Koushik");
        updated.setEmail("sai@gmail.com");
        updated.setContact("9999999999");
        updated.setRole(Role.ADMIN);

        when(repo.findById(1L))
                .thenReturn(Optional.of(user));

        when(repo.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = service.updateUser(1L, updated);

        assertNotNull(response);
        assertEquals("Sai Koushik", response.getName());
        assertEquals("sai@gmail.com", response.getEmail());
        assertEquals("ADMIN", response.getRole());

        verify(repo).save(user);
    }

    // 7. Test updating nonexistent user

    @Test
    void testUpdateInvalidUser() {

        when(repo.findById(99L))
                .thenReturn(Optional.empty());

        UserResponse response = service.updateUser(99L, new User());

        assertNull(response);

        verify(repo, never()).save(any(User.class));
    }

    // 8. Test deleting existing user

    @Test
    void testDeleteUser() {

        when(repo.existsById(1L)).thenReturn(true);

        service.deleteUser(1L);

        verify(repo, times(1)).deleteById(1L);
    }

    // 9. Test deleting nonexistent user

    @Test
    void testDeleteInvalidUser() {

        when(repo.existsById(99L)).thenReturn(false);

        service.deleteUser(99L);

        verify(repo, never()).deleteById(99L);
    }

    // 10. Test ProductService communication

    @Test
    void testDisplayAllProducts() {

        List<ProductResponse> products =
                Collections.emptyList();

        when(productclient.displayAllProducts())
                .thenReturn(products);

        List<ProductResponse> response =
                service.displayAllProducts();

        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(productclient).displayAllProducts();
    }

    // 11. Test successful login

    @Test
    void testUserLoginSuccess() {

        LoginRequest request = new LoginRequest();

        request.setEmail("koushik@gmail.com");
        request.setPassword("password123");

        when(repo.findByEmail("koushik@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123", "encoded123"))
                .thenReturn(true);

        when(jwtUtil.generateToken(any(UserDetails.class)))
                .thenReturn("test-jwt-token");

        LoginResponse response = service.userLogin(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Koushik", response.getName());
        assertEquals("koushik@gmail.com", response.getEmail());
        assertEquals("USER", response.getRole());
        assertEquals("test-jwt-token", response.getToken());

        verify(jwtUtil).generateToken(any(UserDetails.class));
    }

    // 12. Test login with incorrect password

    @Test
    void testUserLoginWrongPassword() {

        LoginRequest request = new LoginRequest();

        request.setEmail("koushik@gmail.com");
        request.setPassword("wrongpassword");

        when(repo.findByEmail("koushik@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongpassword", "encoded123"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.userLogin(request)
        );

        assertEquals(
                "Invalid Email or Password",
                exception.getMessage()
        );

        verify(jwtUtil, never())
                .generateToken(any(UserDetails.class));
    }

    // 13. Test login with invalid email

    @Test
    void testUserLoginInvalidEmail() {

        LoginRequest request = new LoginRequest();

        request.setEmail("unknown@gmail.com");
        request.setPassword("password123");

        when(repo.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.userLogin(request)
        );

        assertEquals(
                "Invalid Email or Password",
                exception.getMessage()
        );
    }

    // 14. Test loading user by username

    @Test
    void testLoadUserByUsername() {

        when(repo.findByEmail("koushik@gmail.com"))
                .thenReturn(Optional.of(user));

        UserDetails details =
                service.loadUserByUsername("koushik@gmail.com");

        assertNotNull(details);

        assertEquals(
                "koushik@gmail.com",
                details.getUsername()
        );

        assertEquals("encoded123", details.getPassword());

        assertTrue(
                details.getAuthorities().stream()
                .anyMatch(a ->
                    a.getAuthority().equals("ROLE_USER"))
        );
    }

    // 15. Test loading nonexistent username

    @Test
    void testLoadInvalidUsername() {

        when(repo.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("unknown@gmail.com")
        );
    }
}
