package com.estudo.medicos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

// Define as informações gerais exibidas na documentação da API
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI medicosOpenAPI() {
        return new OpenAPI().info(new Info()
            .title("API de Médicos")
            .description("Cadastro e gerenciamento dos médicos da clínica.")
            .version("v1"));
    }
}