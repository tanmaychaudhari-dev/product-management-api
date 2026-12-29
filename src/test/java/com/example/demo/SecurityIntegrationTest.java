package com.example.demo;

import com.example.demo.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {

        User user = new User();
        user.setUsername("tanmay");
        user.setPassword(passwordEncoder.encode("test123"));
        user.setRole(Role.USER);

        userRepository.save(user);

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);
    }

    @Test
    void testPublicEndpoint() throws Exception {

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk());
    }

    @Test
    void testUnauthorizedAccess() throws Exception {

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Laptop",
                                "price": 60000
                            }
                            """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUserCannotAddProduct() throws Exception {

        String token = jwtService.generateToken("tanmay");

        mockMvc.perform(post("/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Laptop",
                                "price": 60000
                            }
                            """))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAdminCanAddProduct() throws Exception {

        String token = jwtService.generateToken("admin");

        mockMvc.perform(post("/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Laptop",
                                "price": 60000
                            }
                            """))
                .andExpect(status().isOk());
    }

    @Test
    void testAdminJwtAccess() throws Exception {

        String token = jwtService.generateToken("admin");

        mockMvc.perform(post("/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Monitor",
                                "price": 15000
                            }
                            """))
                .andExpect(status().isOk());
    }

    @Test
    void testInvalidJwtAccess() throws Exception {

        mockMvc.perform(post("/products")
                        .header("Authorization", "Bearer invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Monitor",
                                "price": 15000
                            }
                            """))
                .andExpect(status().isUnauthorized());
    }
}