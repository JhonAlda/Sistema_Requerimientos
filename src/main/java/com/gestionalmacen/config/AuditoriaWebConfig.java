package com.gestionalmacen.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.Objects;

@Configuration
public class AuditoriaWebConfig implements WebMvcConfigurer {
    private final AuditoriaInterceptor auditoriaInterceptor;

    public AuditoriaWebConfig(AuditoriaInterceptor auditoriaInterceptor) {
        this.auditoriaInterceptor = auditoriaInterceptor;
    }

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(Objects.requireNonNull(auditoriaInterceptor));
    }
}
