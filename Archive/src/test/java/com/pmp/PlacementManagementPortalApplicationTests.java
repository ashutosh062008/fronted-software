package com.pmp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("h2")
class PlacementManagementPortalApplicationTests {

    @Test
    @DisplayName("Spring Application Context loads and DataSeeder populates DB successfully")
    void contextLoads() {
    }
}

