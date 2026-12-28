package com.gocoffe.api.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.time.Duration;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final Path photosDirectory;

    public WebConfig(@Value("${gocoffe.photos.directory}") Path photosDirectory) {
        this.photosDirectory = photosDirectory;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Cada foto nova tem outro nome, então o navegador pode guardá-la por muito tempo.
        registry.addResourceHandler("/api/photos/**")
                .addResourceLocations(photosDirectory.toUri().toString())
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)));
    }
}
