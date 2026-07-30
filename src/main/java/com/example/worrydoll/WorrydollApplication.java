package com.example.worrydoll;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WorrydollApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorrydollApplication.class, args);
    }

}
