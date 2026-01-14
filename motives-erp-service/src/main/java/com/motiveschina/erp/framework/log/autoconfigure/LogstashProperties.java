package com.motiveschina.erp.framework.log.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "motives.logs.logstash")
public class LogstashProperties {
    private boolean enabled;
    private String host = "localhost:5000";
    private String trustStoreLocation;
    private String trustStorePassword;
}
