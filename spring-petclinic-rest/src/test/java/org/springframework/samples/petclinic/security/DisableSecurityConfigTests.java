package org.springframework.samples.petclinic.security;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootTest(properties = "petclinic.security.enable=false")
class DisableSecurityConfigTests {

    @Autowired
    ApplicationContext context;

    @Autowired(required = false)
    SecurityFilterChain securityFilterChain;

    @Test
    void contextLoadsAndCreatesSecurityFilterChain() {
        // Configuration should be active (property set to false)
        assertNotNull(context.getBean(DisableSecurityConfig.class));
        // Filter chain bean should be present when the configuration is applied
        assertNotNull(securityFilterChain, "SecurityFilterChain should be created by DisableSecurityConfig");
    }
}