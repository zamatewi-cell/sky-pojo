package com.sky.config;

import com.sky.utils.PasswordUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ProductionSecurityValidatorTest {

    @Test
    void validateShouldPassWhenSecuritySettingsAreExplicit() {
        ProductionSecurityValidator validator = newValidator(
                "prod-only-secret",
                PasswordUtil.hashPassword("custom-admin-pass"),
                PasswordUtil.hashPassword("custom-merchant-pass"),
                "https://admin.example,https://merchant.example"
        );

        Assertions.assertDoesNotThrow(validator::validate);
    }

    @Test
    void validateShouldRejectDefaultJwtSecret() {
        ProductionSecurityValidator validator = newValidator(
                "CHANGE_ME_JWT_SECRET",
                PasswordUtil.hashPassword("custom-admin-pass"),
                PasswordUtil.hashPassword("custom-merchant-pass"),
                "https://admin.example"
        );

        IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class, validator::validate);

        Assertions.assertTrue(exception.getMessage().contains("sky.jwt.secret"));
    }

    @Test
    void validateShouldRejectMissingJwtSecret() {
        ProductionSecurityValidator validator = newValidator(
                null,
                PasswordUtil.hashPassword("custom-admin-pass"),
                PasswordUtil.hashPassword("custom-merchant-pass"),
                "https://admin.example"
        );

        IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class, validator::validate);

        Assertions.assertTrue(exception.getMessage().contains("sky.jwt.secret"));
    }

    @Test
    void validateShouldRejectDefaultPlaintextAdminPassword() {
        ProductionSecurityValidator validator = newValidator(
                "prod-only-secret",
                "admin123456",
                PasswordUtil.hashPassword("custom-merchant-pass"),
                "https://admin.example"
        );

        IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class, validator::validate);

        Assertions.assertTrue(exception.getMessage().contains("sky.auth.admin-password"));
    }

    @Test
    void validateShouldRejectMissingAdminPassword() {
        ProductionSecurityValidator validator = newValidator(
                "prod-only-secret",
                null,
                PasswordUtil.hashPassword("custom-merchant-pass"),
                "https://admin.example"
        );

        IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class, validator::validate);

        Assertions.assertTrue(exception.getMessage().contains("sky.auth.admin-password"));
    }

    @Test
    void validateShouldRejectDefaultMerchantPasswordHash() {
        ProductionSecurityValidator validator = newValidator(
                "prod-only-secret",
                PasswordUtil.hashPassword("custom-admin-pass"),
                PasswordUtil.hashPassword("merchant123456"),
                "https://merchant.example"
        );

        IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class, validator::validate);

        Assertions.assertTrue(exception.getMessage().contains("sky.auth.merchant-password"));
    }

    @Test
    void validateShouldRejectBlankOrWildcardOrigins() {
        ProductionSecurityValidator blankOriginsValidator = newValidator(
                "prod-only-secret",
                PasswordUtil.hashPassword("custom-admin-pass"),
                PasswordUtil.hashPassword("custom-merchant-pass"),
                " "
        );
        ProductionSecurityValidator wildcardOriginsValidator = newValidator(
                "prod-only-secret",
                PasswordUtil.hashPassword("custom-admin-pass"),
                PasswordUtil.hashPassword("custom-merchant-pass"),
                "https://admin.example,*"
        );

        IllegalStateException blankException = Assertions.assertThrows(IllegalStateException.class, blankOriginsValidator::validate);
        IllegalStateException wildcardException = Assertions.assertThrows(IllegalStateException.class, wildcardOriginsValidator::validate);

        Assertions.assertTrue(blankException.getMessage().contains("allowed-origins"));
        Assertions.assertTrue(wildcardException.getMessage().contains("allowed-origins"));
    }

    @Test
    void validateShouldRejectOriginsContainingBlankEntry() {
        ProductionSecurityValidator validator = newValidator(
                "prod-only-secret",
                PasswordUtil.hashPassword("custom-admin-pass"),
                PasswordUtil.hashPassword("custom-merchant-pass"),
                "https://admin.example,   ,https://merchant.example"
        );

        IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class, validator::validate);

        Assertions.assertTrue(exception.getMessage().contains("allowed-origins"));
    }

    private ProductionSecurityValidator newValidator(
            String jwtSecret,
            String adminPassword,
            String merchantPassword,
            String allowedOrigins
    ) {
        ProductionSecurityValidator validator = new ProductionSecurityValidator();
        ReflectionTestUtils.setField(validator, "jwtSecret", jwtSecret);
        ReflectionTestUtils.setField(validator, "adminPassword", adminPassword);
        ReflectionTestUtils.setField(validator, "merchantPassword", merchantPassword);
        ReflectionTestUtils.setField(validator, "allowedOrigins", allowedOrigins);
        return validator;
    }
}
