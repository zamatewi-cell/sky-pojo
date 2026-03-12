package com.sky.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT utility.
 */
public class JwtUtil {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_ROLE = "role";

    private static volatile String secret = "CHANGE_ME_JWT_SECRET";
    private static volatile long expiration = 86400000L;

    private JwtUtil() {
    }

    /**
     * Configure runtime JWT settings.
     */
    public static void configure(String jwtSecret, Long jwtExpiration) {
        if (StringUtils.hasText(jwtSecret)) {
            secret = jwtSecret;
        }
        if (jwtExpiration != null && jwtExpiration > 0) {
            expiration = jwtExpiration;
        }
    }

    /**
     * Create token without an explicit role claim.
     */
    public static String createToken(Long userId, String username) {
        return createToken(userId, username, null);
    }

    /**
     * Create token with an optional role claim.
     */
    public static String createToken(Long userId, String username, String role) {
        Date expireDate = new Date(System.currentTimeMillis() + expiration);
        Map<String, Object> header = new HashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        JWTCreator.Builder builder = JWT.create()
                .withHeader(header)
                .withClaim(CLAIM_USER_ID, userId)
                .withClaim(CLAIM_USERNAME, username)
                .withExpiresAt(expireDate);
        if (StringUtils.hasText(role)) {
            builder.withClaim(CLAIM_ROLE, role);
        }
        return builder.sign(Algorithm.HMAC256(secret));
    }

    /**
     * Verify token validity.
     */
    public static DecodedJWT verifyToken(String token) {
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret)).build();
        return verifier.verify(token);
    }

    /**
     * Get user id from token.
     */
    public static Long getUserId(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getClaim(CLAIM_USER_ID).asLong();
    }

    /**
     * Get username from token.
     */
    public static String getUsername(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getClaim(CLAIM_USERNAME).asString();
    }

    /**
     * Get role from token.
     */
    public static String getRole(String token) {
        return getRole(JWT.decode(token));
    }

    /**
     * Get role from decoded JWT.
     */
    public static String getRole(DecodedJWT jwt) {
        return jwt.getClaim(CLAIM_ROLE).asString();
    }
}
