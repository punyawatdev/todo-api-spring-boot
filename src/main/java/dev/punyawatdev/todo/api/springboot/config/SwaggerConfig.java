package dev.punyawatdev.todo.api.springboot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI todoApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Todo API")
                        .description("RESTful API for managing todos with Spring Boot and MongoDB")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Punyawatdev")
                                .email("punyawatdev@gmail.com")));
    }
}
