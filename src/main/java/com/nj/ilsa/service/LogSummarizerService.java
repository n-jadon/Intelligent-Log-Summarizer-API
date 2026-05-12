package com.nj.ilsa.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nj.ilsa.config.GeminiProperties;
import com.nj.ilsa.dto.LogSummaryResponse;
import com.nj.ilsa.dto.gemini.GeminiRequest;
import com.nj.ilsa.dto.gemini.GeminiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Service to handle log summarization using Gemini API
 */
@Slf4j
@Service
public class LogSummarizerService {
    private final GeminiProperties geminiProperties;
    private final RestTemplate restTemplate;
    private final Gson gson;

    public LogSummarizerService(GeminiProperties geminiProperties, RestTemplate restTemplate) {
        this.geminiProperties = geminiProperties;
        this.restTemplate = restTemplate;
        this.gson = new Gson();
    }

    /**
     * Summarizes logs using Gemini API and returns structured response
     *
     * @param logContent the raw log content to summarize
     * @return LogSummaryResponse containing root cause and suggested fix
     */
    public LogSummaryResponse summarizeLogs(String logContent) {
        log.info("Starting log summarization processing");

        try {
            // Prepare the prompt
            String prompt = buildPrompt(logContent);

            // Create Gemini API request
            GeminiRequest request = createGeminiRequest(prompt);

            // Call Gemini API
            String response = callGeminiAPI(request);

            // Parse the response and extract summary
            return parseGeminiResponse(response);

        } catch (Exception e) {
            log.error("Error while summarizing logs", e);
            throw new RuntimeException("Failed to summarize logs: " + e.getMessage(), e);
        }
    }

    /**
     * Builds a structured prompt for the Gemini API
     */
    private String buildPrompt(String logContent) {
        return """
                You are an expert DevOps engineer analyzing system logs.
                Analyze the following application logs or stack trace and extract the root cause, a suggested fix, and a brief summary.

                Logs to analyze:
                """ + logContent;
    }

    /**
     * Creates a Gemini API request object with Strict Response Schemas
     */
    private GeminiRequest createGeminiRequest(String prompt) {
        // 1. Set up the text payload
        GeminiRequest.Content.Part part = new GeminiRequest.Content.Part();
        part.setText(prompt);

        GeminiRequest.Content content = new GeminiRequest.Content();
        content.setParts(List.of(part));

        // 2. Define the exact JSON Schema properties
        GeminiRequest.SchemaProperty rootCauseProp = new GeminiRequest.SchemaProperty("STRING", "Brief explanation of what caused the error");
        GeminiRequest.SchemaProperty suggestedFixProp = new GeminiRequest.SchemaProperty("STRING", "Concrete steps to fix the issue");
        GeminiRequest.SchemaProperty summaryProp = new GeminiRequest.SchemaProperty("STRING", "Brief overall summary");

        // 3. Build the Schema Object
        GeminiRequest.ResponseSchema schema = new GeminiRequest.ResponseSchema();
        schema.setType("OBJECT");
        schema.setProperties(java.util.Map.of(
                "rootCause", rootCauseProp,
                "suggestedFix", suggestedFixProp,
                "summary", summaryProp
        ));
        schema.setRequired(List.of("rootCause", "suggestedFix", "summary"));

        // 4. Configure Generation Settings
        GeminiRequest.GenerationConfig config = new GeminiRequest.GenerationConfig();
        config.setResponseMimeType("application/json");
        config.setResponseSchema(schema);

        // 5. Assemble final request
        GeminiRequest request = new GeminiRequest();
        request.setContents(List.of(content));
        request.setGenerationConfig(config);

        return request;
    }

    /**
     * Calls the Gemini API endpoint
     */
    private String callGeminiAPI(GeminiRequest request) {
        log.debug("Calling Gemini API with endpoint: {}", geminiProperties.getApiEndpoint());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(gson.toJson(request), headers);

        // Add API key to the URL as query parameter
        String apiUrl = geminiProperties.getApiEndpoint() + "?key=" +
                URLEncoder.encode(geminiProperties.getApiKey(), StandardCharsets.UTF_8);

        ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Gemini API returned error status: {}", response.getStatusCode());
            throw new RuntimeException("Gemini API call failed with status: " + response.getStatusCode());
        }

        log.debug("Received response from Gemini API");
        return response.getBody();
    }

    /**
     * Parses the Gemini API response and extracts the structured summary
     */
    private LogSummaryResponse parseGeminiResponse(String responseBody) {
        try {
            log.debug("Parsing Gemini API response");

            // Parse the Gemini response using Gson
            GeminiResponse geminiResponse = gson.fromJson(responseBody, GeminiResponse.class);

            if (geminiResponse.getCandidates() == null || geminiResponse.getCandidates().isEmpty()) {
                throw new RuntimeException("No candidates found in Gemini response");
            }

            String responseText = geminiResponse.getCandidates().get(0).getContent()
                    .getParts().get(0).getText();

            log.debug("Extracted response text from Gemini API");

            // Parse the JSON response from Gemini
            JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();

            LogSummaryResponse summary = new LogSummaryResponse();
            summary.setRootCause(jsonResponse.get("rootCause").getAsString());
            summary.setSuggestedFix(jsonResponse.get("suggestedFix").getAsString());
            summary.setSummary(jsonResponse.get("summary").getAsString());

            log.info("Successfully parsed log summary from Gemini API");
            return summary;

        } catch (Exception e) {
            log.error("Error parsing Gemini API response", e);
            throw new RuntimeException("Failed to parse Gemini API response: " + e.getMessage(), e);
        }
    }
}

