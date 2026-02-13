package com.gsa.show.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Show Management Service API")
                        .version("v1.0.0")
                        .description("APIs for managing movie shows, scheduling, and browsing theatres by movie and date.")
                        .contact(new Contact()
                                .name("Platform Engineering Team")
                                .email("support@gsa.com")
                                .url("https://gsa.com"))
                        .license(new License()
                                .name("Internal License")
                                .url("https://gsa.com/license"))
                )
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server")
                ))
                .externalDocs(new ExternalDocumentation()
                        .description("Project Documentation")
                        .url("https://gsa.com/docs"));
    }
}

