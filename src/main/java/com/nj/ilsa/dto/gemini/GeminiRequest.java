package com.nj.ilsa.dto.gemini;

import com.google.gson.annotations.SerializedName;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * DTO for Gemini API request structure
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiRequest {
    private List<Content> contents;

    @SerializedName("generationConfig")
    private GenerationConfig generationConfig;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private List<Part> parts;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Part {
            private String text;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationConfig {
        @SerializedName("response_mime_type")
        private String responseMimeType;

        @SerializedName("response_schema")
        private ResponseSchema responseSchema;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SchemaProperty {
        private String type;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseSchema {
        private String type;
        private Map<String, SchemaProperty> properties;
        private List<String> required;
        private ResponseSchema items; // NEW: Required for defining Array types
    }

}

