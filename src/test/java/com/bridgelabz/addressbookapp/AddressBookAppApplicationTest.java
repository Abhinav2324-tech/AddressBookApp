/*
 * Checks application startup, its packaged defaults, MVC infrastructure, and HTTP errors.
 */
package com.bridgelabz.addressbookapp;

import java.io.IOException;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.servlet.mvc.support.DefaultHandlerExceptionResolver;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class AddressBookAppApplicationTest {

    @Autowired
    WebApplicationContext context;

    @Autowired
    Environment environment;

    private MockMvc mvc;

    @BeforeEach
    void buildMvc() {
        // Exercise error dispatch against the actual application context.
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private Properties properties() throws IOException {
        // Read the defaults packaged with the application.
        var properties = new Properties();
        try (var input = getClass().getResourceAsStream("/application.properties")) {
            properties.load(input);
        }
        return properties;
    }

    @Test
    void loadsTheApplicationConfiguration() throws Exception {
        // Check that the code loads the application configuration.
        assertNotNull(context.getBean(AddressBookAppApplication.class));
    }

    @Test
    void declaresSpringBootApplication() throws Exception {
        // Exercise declares spring boot application and check the expected outcome.
        assertTrue(AddressBookAppApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

    @Test
    void usesTheApplicationName() throws Exception {
        // Check that the code uses the application name.
        assertEquals("AddressBookApp", environment.getProperty("spring.application.name"));
    }

    @Test
    void startsWithTheServletContext() throws Exception {
        // Exercise starts with the servlet context and check the expected outcome.
        assertInstanceOf(WebApplicationContext.class, context);
    }

    @Test
    void usesTheIsolatedTestProfile() throws Exception {
        // Check that the code uses the isolated test profile.
        assertTrue(environment.matchesProfiles("test"));
    }

    @Test
    void packagesApplicationProperties() throws Exception {
        // Open the classpath resource that supplies the application defaults.
        try (var input = AddressBookAppApplication.class.getResourceAsStream("/application.properties")) {
            assertNotNull(input);
        }
    }

    @Test
    void declaresTheExpectedApplicationName() throws Exception {
        // Check the packaged application name before any test overrides are applied.
        assertEquals("AddressBookApp", properties().getProperty("spring.application.name"));
    }

    @Test
    void canLoadTheApplicationClassFromItsPackage() throws Exception {
        // Resolve the class by its qualified name to check the package entry point.
        assertSame(AddressBookAppApplication.class, Class.forName(AddressBookAppApplication.class.getName()));
    }

    @Test
    void declaresAVoidStaticMainMethod() throws Exception {
        // Use reflection to check the main method has a JVM-compatible signature.
        var main = AddressBookAppApplication.class.getMethod("main", String[].class);
        assertEquals(void.class, main.getReturnType());
        assertTrue(java.lang.reflect.Modifier.isStatic(main.getModifiers()));
    }

    @Test
    void doesNotOverrideSpringBootServletMode() throws Exception {
        // Check that the packaged settings leave the Spring web mode at its default.
        assertNull(properties().getProperty("spring.main.web-application-type"));
    }

    @Test
    void returnsNotFoundForUnmappedRoutes() throws Exception {
        // Request a path with no registered handler and expect HTTP 404.
        mvc.perform(get("/no-such-application-route")).andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundForUnmappedStaticResources() throws Exception {
        // Request an absent static asset and expect HTTP 404.
        mvc.perform(get("/no-such-test-file.css")).andExpect(status().isNotFound());
    }

    @Test
    void usesServerErrorForUnclassifiedError() throws Exception {
        // Reach the error endpoint without a status override and expect the default HTTP 500.
        mvc.perform(get("/error").accept("application/json")).andExpect(status().isInternalServerError());
    }

    @Test
    void reportsStatusFromTheServletErrorDispatch() throws Exception {
        // Supply the servlet error status and check that both the HTTP status and body report it.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 403).accept("application/json"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void omitsInternalExceptionDetailsFromPublicErrors() throws Exception {
        // Simulate an internal failure and check the public response omits exception internals.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 500)
                .requestAttr("jakarta.servlet.error.message", "internal database detail").accept("application/json"))
            .andExpect(jsonPath("$.trace").doesNotExist()).andExpect(jsonPath("$.exception").doesNotExist());
    }

    @Test
    void configuresAnnotatedRequestMapping() throws Exception {
        // Confirm Spring has registered the handler mapping used by annotated controllers.
        assertNotNull(context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class));
    }

    @Test
    void installsTheHandlerAdapter() throws Exception {
        // Check that the MVC adapter supports a handler registered by the application.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).supports(context.getBean(RequestMappingHandlerMapping.class).getHandlerMethods().values().iterator().next()));
    }

    @Test
    void canWritePlainTextResponses() throws Exception {
        // Find a converter that can write the plain-text response used by the early controller.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter instanceof StringHttpMessageConverter && converter.canWrite(String.class, MediaType.TEXT_PLAIN)));
    }

    @Test
    void canWriteJsonResponses() throws Exception {
        // Find a converter that can write structured JSON responses.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter.canWrite(java.util.Map.class, MediaType.APPLICATION_JSON)));
    }

    @Test
    void registersDefaultMvcExceptionResolver() throws Exception {
        // Check the MVC resolver chain handles framework request errors.
        var resolver = (org.springframework.web.servlet.handler.HandlerExceptionResolverComposite) context.getBean("handlerExceptionResolver");
        assertTrue(resolver.getExceptionResolvers().stream().anyMatch(DefaultHandlerExceptionResolver.class::isInstance));
    }
}
