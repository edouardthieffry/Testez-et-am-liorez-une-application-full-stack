package com.openclassrooms.starterjwt;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class ApplicationCoverageTest {

    @Test void mainDelegatesStartupToSpringApplication() {
        String[] args = {"--spring.main.web-application-type=none"};
        assertNotNull(new SpringBootSecurityJwtApplication());

        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            SpringBootSecurityJwtApplication.main(args);
            springApplication.verify(() -> SpringApplication.run(SpringBootSecurityJwtApplication.class, args));
        }
    }
}
