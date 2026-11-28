package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
class AddressBookAppApplicationTests {

    @Autowired
    ApplicationContext context;

    @Autowired
    Environment environment;

    @Test
    void loadsTheApplicationConfiguration() throws Exception {
        assertNotNull(context.getBean(AddressBookAppApplication.class));
    }

    @Test
    void declaresSpringBootApplication() throws Exception {
        assertTrue(AddressBookAppApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

    @Test
    void usesTheApplicationName() throws Exception {
        assertEquals("AddressBookApp", environment.getProperty("spring.application.name"));
    }

    @Test
    void startsWithTheServletContext() throws Exception {
        assertInstanceOf(WebApplicationContext.class, context);
    }

    @Test
    void usesTheIsolatedTestProfile() throws Exception {
        assertTrue(environment.matchesProfiles("test"));
    }
}
