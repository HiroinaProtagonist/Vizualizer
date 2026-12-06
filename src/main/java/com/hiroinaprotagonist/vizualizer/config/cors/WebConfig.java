package com.hiroinaprotagonist.vizualizer.config.cors;


import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Duration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(FrontendProperties.class)
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    private final FrontendProperties frontend;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(frontend.origins().toArray(String[]::new))
                .allowedMethods(HttpMethod.GET.name())
                .allowedHeaders(HttpHeaders.ACCEPT)
                .allowCredentials(false)
                .maxAge(Duration.ofHours(1).toSeconds());
    }
}
