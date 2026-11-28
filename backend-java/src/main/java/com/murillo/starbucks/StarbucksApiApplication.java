package com.murillo.starbucks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação.
 *
 * Sobe o servidor web embutido (Tomcat) e liga todos os componentes
 * (controllers, services, repositories) encontrados neste pacote e nos subpacotes.
 */
@SpringBootApplication
public class StarbucksApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StarbucksApiApplication.class, args);
    }
}
