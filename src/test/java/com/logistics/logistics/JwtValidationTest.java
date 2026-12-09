package com.logistics.logistics;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.logistics.logistics.model.User;
import com.logistics.logistics.security.JwtService;

@SpringBootTest
class JwtValidationTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void testJwtTokenValidation() {

        User user = User.builder()
                .email("rohit@gmail.com")
                .role(User.Role.CUSTOMER)
                .build();

        String token = jwtService.generateToken(user);

        // Extract email
        String email = jwtService.extractEmail(token);

        assertEquals("rohit@gmail.com", email);

        // Validate correct token
        assertTrue(jwtService.isTokenValid(
                token, "rohit@gmail.com"
        ));

        // Validate incorrect email
        assertFalse(jwtService.isTokenValid(
                token, "wrong@gmail.com"
        ));

        // Validate modified token
        String modifiedToken = token + "invalid";

        assertFalse(jwtService.isTokenValid(
                modifiedToken, "rohit@gmail.com"
        ));
    }
}