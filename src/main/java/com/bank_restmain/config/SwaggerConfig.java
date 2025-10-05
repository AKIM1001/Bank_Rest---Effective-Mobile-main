package com.bank_restmain.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;


/**
 * Конфигурационный класс для настройки OpenAPI / Swagger.
 **/
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Bank_REST-main - Effective Mobilr",
                version = "v1",
                description = "Test task from Effective Mobile on creating a mini transaction system"
        )
)
public class SwaggerConfig {
}