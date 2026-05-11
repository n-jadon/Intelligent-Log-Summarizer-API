package com.nj.ilsa.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuration properties for Gemini API
 * Supports multiple sources for API key (in order of priority):
 * 1. Environment variable: GEMINI_API_KEY
 * 2. Property from application-local.yaml (Spring profile: local)
 * 3. Content from api.key file in project root
 */
@Data
@Slf4j
@Component
@ConfigurationProperties(prefix = "gemini")
public class GeminiProperties {
    private String apiKey;
    private String apiEndpoint;

    @PostConstruct
    public void init() {
        // If API key is not configured, try to load from api.key file
        if (apiKey == null || apiKey.isBlank()) {
            log.debug("API key not found in configuration, attempting to load from api.key file");
            apiKey = loadApiKeyFromFile();
        }

        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Gemini API key is not configured. Please set GEMINI_API_KEY environment variable or provide api.key file");
        } else {
            log.info("Gemini API key successfully configured");
        }
    }

    private String loadApiKeyFromFile() {
        try {
            // Try to read from api.key file in the project root
            Path apiKeyFile = Paths.get("api.key");
            if (Files.exists(apiKeyFile)) {
                String key = Files.readString(apiKeyFile).trim();
                if (!key.isBlank()) {
                    log.info("API key loaded from api.key file");
                    return key;
                }
            }
        } catch (IOException e) {
            log.debug("Could not read api.key file: {}", e.getMessage());
        }
        return null;
    }
}

