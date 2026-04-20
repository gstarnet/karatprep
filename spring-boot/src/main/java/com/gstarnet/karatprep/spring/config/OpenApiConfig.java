package com.gstarnet.karatprep.spring.config;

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
    OpenAPI karatPrepOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Karat Interview Prep Payments API")
                        .version("0.0.1")
                        .description("""
                                Practical Java 21 and Spring Boot 3.5.13 backend examples for payment, order, validation,
                                idempotency, and readiness interview scenarios.

                                Technical representation:
                                - Controllers document the request URL and HTTP contract.
                                - DTO schemas document request and response payloads separately from domain records.
                                - Operation descriptions state the backend problem and the implemented solution.
                                - Examples keep infrastructure in memory so the interview focus stays on service boundaries,
                                  validation, retry safety, and testable design.
                                """)
                        .contact(new Contact()
                                .name("Interview Prep Workspace")
                                .email("example@example.com"))
                        .license(new License()
                                .name("Internal learning example")))
                .servers(List.of(new Server()
                        .url("http://localhost:8080")
                        .description("Local Spring Boot development server")))
                .externalDocs(new ExternalDocumentation()
                        .description("Project README with prep order and commands")
                        .url("/"));
    }
}
