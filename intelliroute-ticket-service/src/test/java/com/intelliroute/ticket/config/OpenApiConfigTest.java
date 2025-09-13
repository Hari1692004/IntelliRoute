package com.intelliroute.ticket.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "openapi.title=IntelliRoute Ticket Service API",
    "openapi.description=API for managing support tickets",
    "openapi.version=1.0.0"
})
class OpenApiConfigTest {

    @Autowired
    private OpenAPI openAPI;

    @Test
    void testOpenAPIConfiguration() {
        assertNotNull(openAPI, "OpenAPI configuration should not be null");
        
        // Test Info
        Info info = openAPI.getInfo();
        assertNotNull(info, "API Info should not be null");
        assertEquals("IntelliRoute Ticket Service API", info.getTitle(), "API title should match");
        assertEquals("1.0.0", info.getVersion(), "API version should match");
        assertTrue(info.getDescription().contains("API for managing support tickets"), "API description should match");
        
        // Test Contact
        assertNotNull(info.getContact(), "Contact information should not be null");
        assertEquals("IntelliRoute Support", info.getContact().getName(), "Contact name should match");
        
        // Test License
        assertNotNull(info.getLicense(), "License information should not be null");
        assertEquals("Proprietary", info.getLicense().getName(), "License name should match");
        
        // Test Servers
        assertNotNull(openAPI.getServers(), "Servers should not be null");
        assertEquals(2, openAPI.getServers().size(), "Should have 2 server configurations");
        
        // Test Security Scheme
        assertNotNull(openAPI.getComponents().getSecuritySchemes(), "Security schemes should not be null");
        SecurityScheme securityScheme = openAPI.getComponents().getSecuritySchemes().get(OpenApiConfig.SECURITY_SCHEME_NAME);
        assertNotNull(securityScheme, "JWT Security Scheme should be configured");
        assertEquals(SecurityScheme.Type.HTTP, securityScheme.getType(), "Security scheme type should be HTTP");
        assertEquals("bearer", securityScheme.getScheme(), "Security scheme should use bearer authentication");
        assertEquals("bearer", securityScheme.getScheme(), "Security scheme should be 'bearer'");
        
        // Test Servers
        assertEquals(2, openAPI.getServers().size(), "Should have two server configurations");
        assertTrue(openAPI.getServers().stream().anyMatch(s -> s.getUrl().contains("localhost")), "Should have local development server");
        assertTrue(openAPI.getServers().stream().anyMatch(s -> s.getUrl().contains("intelliroute.com")), "Should have production server");
    }
}
