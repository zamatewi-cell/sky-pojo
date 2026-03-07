package com.sky.config;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.EnableScheduling;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskConfigurationTest {

    @Test
    void taskConfigurationShouldBeEnableSchedulingConfiguration() {
        TaskConfiguration configuration = new TaskConfiguration();

        assertNotNull(configuration);
        assertTrue(TaskConfiguration.class.isAnnotationPresent(EnableScheduling.class));
    }
}
