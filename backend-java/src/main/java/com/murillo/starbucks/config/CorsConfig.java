package com.murillo.starbucks.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Define quais sites podem chamar a API pelo navegador (CORS).
 *
 * A lista vem da propriedade app.cors.allowed-origins (variável CORS_ALLOWED_ORIGINS):
 *   - local: só o front rodando na própria máquina (localhost e 127.0.0.1, qualquer porta);
 *   - produção: só o domínio da Netlify, configurado no Render.
 * Qualquer outro site recebe 403 no preflight e o navegador bloqueia a chamada.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    // O Spring separa o texto por vírgulas e já entrega um array.
    public CorsConfig(@Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // "Patterns" (e não allowedOrigins) para aceitar o curinga de porta em http://localhost:*.
        registry.addMapping("/**")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("GET", "POST", "DELETE")
                .allowedHeaders("Content-Type");
    }
}
