package com.oneinternational.deviceapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI deviceApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Device Management API")
                        .version("v1")
                        .description("REST API for device-mgmt-service.")
                        .license(new License().name("Proprietary")));
    }
}