package com.sky.config;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.sky.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtConfigurationTest {

    @Test
    void initJwtShouldConfigureJwtUtil() {
        JwtConfiguration configuration = new JwtConfiguration();
        ReflectionTestUtils.setField(configuration, "jwtSecret", "jwt-config-test-secret");
        ReflectionTestUtils.setField(configuration, "jwtExpiration", 60000L);

        configuration.initJwt();

        String token = JwtUtil.createToken(501L, "config-user");
        DecodedJWT decodedJWT = JwtUtil.verifyToken(token);

        assertNotNull(decodedJWT.getExpiresAt());
        assertEquals(501L, decodedJWT.getClaim("userId").asLong());
        assertEquals("config-user", decodedJWT.getClaim("username").asString());
    }
}
