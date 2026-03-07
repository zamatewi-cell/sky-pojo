package com.sky.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务配置
 */
@Configuration
@EnableScheduling
@Slf4j
public class TaskConfiguration {

    public TaskConfiguration() {
        log.info("定时任务配置已启动");
    }
}
