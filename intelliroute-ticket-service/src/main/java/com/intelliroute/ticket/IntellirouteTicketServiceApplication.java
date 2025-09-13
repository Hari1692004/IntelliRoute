package com.intelliroute.ticket;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@OpenAPIDefinition(
    info = @Info(
        title = "IntelliRoute Ticket Service API",
        version = "1.0.0",
        description = "API documentation for the IntelliRoute Ticket Service"
    )
)
@ComponentScan({
    "com.intelliroute.ticket",
    "com.intelliroute.ticket.config"
})
public class IntellirouteTicketServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntellirouteTicketServiceApplication.class, args);
    }
}
