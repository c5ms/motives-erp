package com.motiveschina.erp.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.TimeZone;

@Data
@ConfigurationProperties(prefix = "motives")
public class MotivesProperties {

    private final Json json = new Json();
    private final MotivesOpenapiProperties openapi = new MotivesOpenapiProperties();

    @Data
    public static class Json {
        private String yearMonthFormat = "yyyy-MM";

        private String dateFormat = "yyyy-MM-dd";

        private String timeFormat = "HH:mm:ss";

        private String datetimeFormat = dateFormat + " " + timeFormat;

        private TimeZone timeZone = TimeZone.getDefault();
    }


    @Data
    public static class MotivesOpenapiProperties {
        private String title;
        private String version;
        private String description;
        private String termsOfService;

        private Contact contact = new Contact();
        private License license = new License();

        @Data
        public static class Contact {
            private String name;
            private String url;
            private String email;
        }

        @Data
        public static class License {
            private String name;
            private String url;
        }
    }
}
