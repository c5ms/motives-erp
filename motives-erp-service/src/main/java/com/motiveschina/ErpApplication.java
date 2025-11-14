package com.motiveschina;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableCaching
@EnableJpaAuditing
@EnableScheduling
@SpringBootApplication
public class ErpApplication {

    public static void main(String[] args) {
        var application = new SpringApplication(ErpApplication.class);
        application.setBannerMode(Banner.Mode.OFF);
        application.run(args);
    }

}
