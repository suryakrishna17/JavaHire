package com.javahire.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI javaHireOpenApi() {
        final String schemeName = "basicAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("JavaHire Job Portal REST API")
                        .version("1.0.0")
                        .description("Industry-ready REST API powering JavaHire — 100% Java 25, Spring Boot 4, Virtual Threads, JPA Specifications, Flyway, and RBAC.")
                        .contact(new Contact().name("JavaHire Platform").email("platform@javahire.dev"))
                        .license(new License().name("MIT")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Authenticate with any registered JavaHire email and password, or use an active browser session.")));
    }
}
