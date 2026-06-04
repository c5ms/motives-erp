package com.motiveschina.erp.application.common;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ding-talk")
public class DingProperties {

    private String clientId;
    private String clientSecret;
    private DingApprovalCode code;
    private boolean autoApprovePass;

    @Getter
    @Setter
    public static class DingApprovalCode {
        private String purchase;
        private String production;
        private String quotation;
        private String budget;
        private String receipt;
        private String payment;
        private String cost;
        private String materialPrice;
    }
}
