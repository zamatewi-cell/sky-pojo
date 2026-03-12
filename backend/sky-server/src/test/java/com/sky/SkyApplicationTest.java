package com.sky;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;

class SkyApplicationTest {

    @Test
    void constructorShouldInstantiateApplication() {
        Assertions.assertNotNull(new SkyApplication());
    }

    @Test
    void mainShouldRunSpringApplication() {
        String[] args = {"--spring.profiles.active=test"};

        try (MockedStatic<SpringApplication> springApplication = Mockito.mockStatic(SpringApplication.class)) {
            SkyApplication.main(args);

            springApplication.verify(() -> SpringApplication.run(SkyApplication.class, args));
        }
    }
}
