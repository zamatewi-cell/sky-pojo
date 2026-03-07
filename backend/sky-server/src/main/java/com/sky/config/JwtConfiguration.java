package com.sky.config;

import com.sky.utils.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * JWT 运行时配置
 */
@Configuration
public class JwtConfiguration {

    @Value("${sky.jwt.secret}")
    private String jwtSecret;

    @Value("${sky.jwt.expiration:86400000}")
    private Long jwtExpiration;

    @PostConstruct
    public void initJwt() {
        JwtUtil.configure(jwtSecret, jwtExpiration);
    }
}
