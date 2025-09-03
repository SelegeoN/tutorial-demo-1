package com.selegeon.tutorialdemo1.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // Разрешить CORS для всех путей
                .allowedOrigins("*") // Разрешить запросы с любого домена (в продакшене укажите конкретные домены!)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD") // Разрешенные HTTP-методы
                .allowedHeaders("*"); // Разрешить все заголовки
    }
}
