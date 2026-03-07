package com.sky.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 */
public class JwtUtil {

    private static volatile String secret = "CHANGE_ME_JWT_SECRET";
    private static volatile long expiration = 86400000L;

    private JwtUtil() {
    }

    /**
     * 运行时注入密钥与过期时间，避免仓库硬编码。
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
     * 生成token
     */
    public static String createToken(Long userId, String username) {
        // 过期时间
        Date expireDate = new Date(System.currentTimeMillis() + expiration);
        // 设置Header
        Map<String, Object> header = new HashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        return JWT.create()
                .withHeader(header)
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withExpiresAt(expireDate)
                .sign(Algorithm.HMAC256(secret));
    }

    /**
     * 验证token
     */
    public static DecodedJWT verifyToken(String token) {
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret)).build();
        return verifier.verify(token);
    }

    /**
     * 获取用户ID
     */
    public static Long getUserId(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getClaim("userId").asLong();
    }

    /**
     * 获取用户名
     */
    public static String getUsername(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getClaim("username").asString();
    }
}
