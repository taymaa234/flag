// src/main/java/com/example/config/CorsConfig.java

package com.example.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // كل الروابط
                .allowedOrigins("*") // اسمح لكل المصادر (Postman Web وغيره)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // اسمح بهالطرق
                .allowedHeaders("*"); // كل الهيدرز
    }
}
