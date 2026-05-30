package com.motiveschina.erp.application.common;

import com.motiveschina.erp.application.infra.UserDeptCodeInterceptor;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Slf4j
@Configuration
@EnableConfigurationProperties(AppProperties.class)
@RequiredArgsConstructor
public class AppConfig implements WebMvcConfigurer {

    private final AppProperties appProperties;
    private final UserDeptCodeInterceptor userDeptCodeInterceptor;
    @PostConstruct
    public void init() {
        var userIds = appProperties.getAdmin().getUserIds();
        if (userIds == null || userIds.isEmpty()) {
            log.info("App configuration: no admin userIds configured");
        } else {
            log.info("App configuration: loaded {} admin userIds: {}", userIds.size(), userIds);
        }
    }

    @Override
    public void addInterceptors(@Nonnull InterceptorRegistry registry) {
        registry.addInterceptor(userDeptCodeInterceptor);
    }
}
