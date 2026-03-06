package com.motiveschina.erp.application.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ding-talk")
public class DingProperties {

    private String clientId;
    private String clientSecret;
    private DingApprovalCode code;
    private boolean skip;
}
