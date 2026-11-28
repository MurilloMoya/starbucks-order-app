package com.murillo.starbucks.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Libera o front-end (aberto em outra origem, ex.: Live Server na porta 5501) para chamar a API.
 * Equivale ao app.add_middleware(CORSMiddleware, allow_origins=["*"], ...) do main.py.
 *
 * Em produção, troque "*" pelo domínio real do front.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("*")
                .allowedHeaders("*");
    }
}
