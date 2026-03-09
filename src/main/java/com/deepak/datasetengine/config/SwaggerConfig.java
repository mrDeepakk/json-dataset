package com.deepak.datasetengine.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3 / Swagger configuration.
 * <p>
 * Swagger UI is available at: {@code /swagger-ui.html}
 * OpenAPI JSON spec at: {@code /v3/api-docs}
 */
@Configuration
public class SwaggerConfig {

        @Value("${server.port:8080}")
        private String serverPort;

        @Bean
        public OpenAPI datasetEngineOpenAPI() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("JSON Dataset Engine API")
                                                .version("1.0.0")
                                                .description("""
                                                                REST API for inserting JSON records into named datasets and \
                                                                querying them with dynamic group-by and sort-by operations.
                                                                """)
                                                .contact(new Contact()
                                                                .name("Deepak Kumar")
                                                                .email("deepakk.lpu@gmail.com"))
                                                .license(new License()
                                                                .name("MIT License")
                                                                .url("https://opensource.org/licenses/MIT")))
                                .servers(List.of(
                                                new Server()
                                                                .url("http://localhost:" + serverPort)
                                                                .description("Local development server")));
        }
}
