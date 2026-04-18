package com.motiveschina.erp.application.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Slf4j
@Configuration
@EnableConfigurationProperties(AppProperties.class)
@RequiredArgsConstructor
public class AppConfig {

    private final AppProperties appProperties;

    @PostConstruct
    public void init() {
        var userIds = appProperties.getAdmin().getUserIds();
        if (userIds == null || userIds.isEmpty()) {
            log.info("App configuration: no admin userIds configured");
        } else {
            log.info("App configuration: loaded {} admin userIds: {}", userIds.size(), userIds);
        }
    }
}