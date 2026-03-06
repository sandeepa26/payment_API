package com.myapp.payment_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payment Processing API")
                        .version("1.0")
                        .description(
                                "A secure payment processing REST API for managing "
                                        + "bank accounts, deposits, withdrawals, and transfers. "
                                        + "Built with Spring Boot, Spring Data JPA, and MySQL.")
                        .contact(new Contact()
                                .name("Your Name")
                                .email("your.email@example.com"))
                );
    }
}