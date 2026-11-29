package org.example.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class ApplicationConfig {

    @Bean
    public JsonMapperBuilderCustomizer jsonTimeZoneCustomizer() {
        return builder -> builder.defaultTimeZone(TimeZone.getDefault());
    }
}
