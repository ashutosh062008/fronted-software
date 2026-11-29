package com.pmp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PlacementManagementPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlacementManagementPortalApplication.class, args);
    }
}

