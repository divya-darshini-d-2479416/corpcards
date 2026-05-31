package com.corpcards;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableAsync
@EnableScheduling
@OpenAPIDefinition(
        info = @Info(
                title = "CorpCards API",
                version = "1.0.0",
                description = "Corporate Expense & Credit Card Management Platform",
                contact = @Contact(name = "CorpCards Platform Team", email = "platform@corpcards.com"),
                license = @License(name = "Proprietary", url = "https://corpcards.com/license")
        )
)
public class CorpCardsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CorpCardsApplication.class, args);
    }
}