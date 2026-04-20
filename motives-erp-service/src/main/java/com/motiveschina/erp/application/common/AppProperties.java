package com.motiveschina.erp.application.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Admin admin = new Admin();

    @Data
    public static class Admin {
        private List<String> userIds;

        public boolean containsUserId(String userId) {
            if (userIds == null || userIds.isEmpty()) {
                return false;
            }
            return userIds.contains(userId);
        }
    }
}