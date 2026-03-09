package com.motiveschina.erp.application.common;

import com.aliyun.teaopenapi.models.Config;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DingProperties.class)
@RequiredArgsConstructor
public class DingConfig {
    private final DingProperties dingProperties;

    @Bean
    com.aliyun.dingtalkoauth2_1_0.Client dingOauth2Client() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        com.aliyun.dingtalkoauth2_1_0.Client client = new com.aliyun.dingtalkoauth2_1_0.Client(config);
        return client;
    }


    @Bean
    com.aliyun.dingtalkcontact_1_0.Client dingContactClient() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        com.aliyun.dingtalkcontact_1_0.Client client = new com.aliyun.dingtalkcontact_1_0.Client(config);
        return client;
    }

    @Bean
    com.aliyun.dingtalkworkflow_1_0.Client dingWorkflowClient() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        com.aliyun.dingtalkworkflow_1_0.Client client = new com.aliyun.dingtalkworkflow_1_0.Client(config);
        return client;
    }
}
