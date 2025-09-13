package com.intelliroute.ticket.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * Configuration class for OpenAPI (Swagger) documentation.
 * Defines API metadata and security schemes.
 */
@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Value("${openapi.title}")
    private String title;
    
    @Value("${openapi.description}")
    private String description;
    
    @Value("${openapi.version}")
    private String version;
    
    @Value("${openapi.contact.name}")
    private String contactName;
    
    @Value("${openapi.contact.email}")
    private String contactEmail;
    
    @Value("${openapi.contact.url}")
    private String contactUrl;
    
    @Value("${openapi.license.name}")
    private String licenseName;
    
    @Value("${openapi.license.url}")
    private String licenseUrl;

    /**
     * Creates the main OpenAPI configuration with security schemes and API documentation.
     * @return Configured OpenAPI instance
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // Define the security scheme
        SecurityScheme securityScheme = new SecurityScheme()
                .name(SECURITY_SCHEME_NAME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("JWT authentication using the Bearer scheme. Example: \"Authorization: Bearer {token}\"");

        // Define servers (useful for different environments)
        Server localServer = new Server()
                .url("http://localhost:8080")
                .description("Local development server");

        Server prodServer = new Server()
                .url("https://api.intelliroute.com")
                .description("Production server");

        return new OpenAPI()
                .info(apiInfo())
                .servers(Arrays.asList(localServer, prodServer))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, securityScheme));
    }

    /**
     * Creates API info for the OpenAPI documentation
     */
    private Info apiInfo() {
        // Create contact information
        Contact contact = new Contact()
                .name(contactName)
                .url(contactUrl)
                .email(contactEmail);

        // Create license information
        License license = new License()
                .name(licenseName)
                .url(licenseUrl);

        // Build the info object
        return new Info()
                .title(title)
                .description(description + "\n\n## API Documentation" +
                        "\n### Rate Limiting" +
                        "\nThe API implements rate limiting based on endpoint type and user authentication status. " +
                        "Check the response headers for rate limit information." +
                        "\n\n### Authentication" +
                        "\nThis API uses JWT for authentication. Include the token in the `Authorization` header using the `Bearer` scheme.")
                .version(version)
                .contact(contact)
                .license(license)
                .termsOfService(contactUrl + "/terms");
    }
}
