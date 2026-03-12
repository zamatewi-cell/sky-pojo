package com.sky.config;

import com.sky.utils.PasswordUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * Fails fast in production when insecure defaults are still enabled.
 */
@Component
@Profile("prod")
public class ProductionSecurityValidator {

    private static final String DEFAULT_JWT_SECRET = "CHANGE_ME_JWT_SECRET";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123456";
    private static final String DEFAULT_MERCHANT_PASSWORD = "merchant123456";

    @Value("${sky.jwt.secret}")
    private String jwtSecret;

    @Value("${sky.auth.admin-password:admin123456}")
    private String adminPassword;

    @Value("${sky.auth.merchant-password:merchant123456}")
    private String merchantPassword;

    @Value("${sky.security.cors.allowed-origins:}")
    private String allowedOrigins;

    @PostConstruct
    public void validate() {
        requireNotDefault(jwtSecret, DEFAULT_JWT_SECRET, "sky.jwt.secret");
        requireNotDefaultPassword(adminPassword, DEFAULT_ADMIN_PASSWORD, "sky.auth.admin-password");
        requireNotDefaultPassword(merchantPassword, DEFAULT_MERCHANT_PASSWORD, "sky.auth.merchant-password");
        requireExplicitOrigins(allowedOrigins);
    }

    private void requireNotDefault(String configuredValue, String defaultValue, String propertyName) {
        String value = configuredValue == null ? null : configuredValue.trim();
        if (!StringUtils.hasText(value) || defaultValue.equals(value)) {
            throw new IllegalStateException(propertyName + " must be overridden in the prod profile");
        }
    }

    private void requireNotDefaultPassword(String configuredValue, String defaultValue, String propertyName) {
        String value = configuredValue == null ? null : configuredValue.trim();
        if (!StringUtils.hasText(value)
                || defaultValue.equals(value)
                || PasswordUtil.matches(defaultValue, value)) {
            throw new IllegalStateException(propertyName + " must not use the default password in the prod profile");
        }
    }

    private void requireExplicitOrigins(String configuredOrigins) {
        if (!StringUtils.hasText(configuredOrigins)) {
            throw new IllegalStateException("sky.security.cors.allowed-origins must be explicitly configured in the prod profile");
        }

        boolean wildcardConfigured = Arrays.stream(configuredOrigins.split(","))
                .map(String::trim)
                .anyMatch(origin -> origin.isEmpty() || "*".equals(origin));
        if (wildcardConfigured) {
            throw new IllegalStateException("sky.security.cors.allowed-origins must not use wildcard values in the prod profile");
        }
    }
}
