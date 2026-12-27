package com.sunil.authservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.sunil.authservice.entity.Role;
import com.sunil.authservice.entity.User;
import com.sunil.authservice.repository.UserRepository;
import com.sunil.authservice.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private User regularUser;
    private User otherUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        regularUser = createTestUser("User One", "user1.test@example.com", Role.ROLE_USER);
        otherUser = createTestUser("User Two", "user2.test@example.com", Role.ROLE_USER);
        adminUser = createTestUser("Admin User", "admin.test@example.com", Role.ROLE_ADMIN);
    }

    private User createTestUser(String fullName, String email, Role role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("Password@123"));
        user.setRole(role);
        return userRepository.save(user);
    }

    @Test
    void unauthenticatedRequest_returns401Json() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void regularUserAccessingOwnProfile_returns200() throws Exception {
        String token = jwtService.generateToken(regularUser);

        mockMvc.perform(get("/api/v1/users/" + regularUser.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user1.test@example.com"));
    }

    @Test
    void regularUserAccessingAnotherUsersProfile_returns403() throws Exception {
        String token = jwtService.generateToken(regularUser);

        mockMvc.perform(get("/api/v1/users/" + otherUser.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void regularUserAccessingAdminEndpoint_returns403() throws Exception {
        String token = jwtService.generateToken(regularUser);

        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminUserAccessingAdminEndpointAndAnyProfile_returns200() throws Exception {
        String adminToken = jwtService.generateToken(adminUser);

        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/" + regularUser.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user1.test@example.com"));
    }
}
