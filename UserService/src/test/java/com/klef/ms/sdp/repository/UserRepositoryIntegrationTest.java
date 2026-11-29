
package com.klef.ms.sdp.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.klef.ms.sdp.entity.Role;
import com.klef.ms.sdp.entity.User;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@ActiveProfiles("test")
@Transactional
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository repo;

    // 1. Test saving a user into MySQL

    @Test
    void testSaveUser() {

        User user = new User();

        user.setName("Test Koushik");
        user.setEmail("test1@gmail.com");
        user.setPassword("encodedPassword123");
        user.setContact("9000000001");
        user.setRole(Role.USER);

        User savedUser = repo.saveAndFlush(user);

        assertNotNull(savedUser.getId());
        assertEquals("Test Koushik", savedUser.getName());
        assertEquals("test1@gmail.com", savedUser.getEmail());

        System.out.println("User saved successfully in MySQL");
    }

    // 2. Test retrieving user by ID

    @Test
    void testFindUserById() {

        User user = new User();

        user.setName("Test User");
        user.setEmail("test2@gmail.com");
        user.setPassword("encoded123");
        user.setContact("9000000002");
        user.setRole(Role.USER);

        User savedUser = repo.saveAndFlush(user);

        Optional<User> result =
                repo.findById(savedUser.getId());

        assertTrue(result.isPresent());
        assertEquals("Test User", result.get().getName());

        System.out.println("User retrieved by ID successfully");
    }

    // 3. Test retrieving user by email

    @Test
    void testFindByEmail() {

        User user = new User();

        user.setName("Email Test");
        user.setEmail("test3@gmail.com");
        user.setPassword("encoded123");
        user.setContact("9000000003");
        user.setRole(Role.ADMIN);

        repo.saveAndFlush(user);

        Optional<User> result =
                repo.findByEmail("test3@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("Email Test", result.get().getName());
        assertEquals(Role.ADMIN, result.get().getRole());

        System.out.println("User retrieved by email successfully");
    }

    // 4. Test retrieving all users

    @Test
    void testFindAllUsers() {

        User user = new User();

        user.setName("All Users Test");
        user.setEmail("test4@gmail.com");
        user.setPassword("encoded123");
        user.setContact("9000000004");
        user.setRole(Role.USER);

        repo.saveAndFlush(user);

        List<User> users = repo.findAll();

        assertFalse(users.isEmpty());

        System.out.println("All users retrieved successfully");
    }

    // 5. Test checking nonexistent user

    @Test
    void testFindInvalidUser() {

        Optional<User> result =
                repo.findByEmail("unknown@gmail.com");

        assertTrue(result.isEmpty());

        System.out.println("Invalid user correctly not found");
    }

    // 6. Test updating a user

    @Test
    void testUpdateUser() {

        User user = new User();

        user.setName("Old Name");
        user.setEmail("test6@gmail.com");
        user.setPassword("encoded123");
        user.setContact("9000000006");
        user.setRole(Role.USER);

        User savedUser = repo.saveAndFlush(user);

        savedUser.setName("Updated Name");

        User updatedUser = repo.saveAndFlush(savedUser);

        assertEquals("Updated Name", updatedUser.getName());

        System.out.println("User updated successfully");
    }

    // 7. Test deleting a user

    @Test
    void testDeleteUser() {

        User user = new User();

        user.setName("Delete Test");
        user.setEmail("test7@gmail.com");
        user.setPassword("encoded123");
        user.setContact("9000000007");
        user.setRole(Role.USER);

        User savedUser = repo.saveAndFlush(user);

        Long id = savedUser.getId();

        repo.deleteById(id);
        repo.flush();

        Optional<User> result = repo.findById(id);

        assertTrue(result.isEmpty());

        System.out.println("User deleted successfully");
    }
}
