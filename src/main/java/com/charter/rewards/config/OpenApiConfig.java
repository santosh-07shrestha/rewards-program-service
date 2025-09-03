package com.charter.rewards.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(info = @Info(title = "${springdoc.api-docs.service.title}", description = "${springdoc.api-docs.service.description}"))
public class OpenApiConfig {

}
