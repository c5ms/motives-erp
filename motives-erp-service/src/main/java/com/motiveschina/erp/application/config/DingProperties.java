package com.motiveschina.erp.application.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@Data
@ConfigurationProperties(prefix = "ding-talk")
public class DingProperties {

    private String clientId;
    private String clientSecret;
    private Map<String, String> processMap;
}
