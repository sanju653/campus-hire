package com.smartplacement.smartplacement.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    // Comma-separated list of candidate models in priority order
    @Value("${gemini.api.models:gemini-3.5-flash,gemini-flash-latest,gemini-3.8-flash,gemini-3.1-flash-lite,gemini-3-flash-preview}")
    private String configuredModels;

    private final ObjectMapper objectMapper =new ObjectMapper() ;

    public String generateJsonResponse(String prompt) {
        String trimmedKey = apiKey == null ? "" : apiKey.trim();
        if (trimmedKey.isEmpty() || trimmedKey.equals("YOUR_GEMINI_API_KEY_HERE")) {
            log.warn("Gemini API key is not configured.");
            throw new RuntimeException("API key missing");
        }

        List<String> models = Arrays.stream(configuredModels.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        if (models.isEmpty()) {
            throw new RuntimeException("No Gemini models configured");
        }

        RestClient restClient = RestClient.create();

        Map<String, Object> textPart = Map.of("text", prompt);
        Map<String, Object> parts = Map.of("parts", List.of(textPart));
        Map<String, Object> config = Map.of("responseMimeType", "application/json");

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(parts));
        requestBody.put("generationConfig", config);

        // --- Multi-Model Cascade: Tries each model in order ---
        for (String modelName : models) {
            String cleanModel = modelName.startsWith("models/") ? modelName.substring(7) : modelName;
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + cleanModel + ":generateContent";

            try {
                log.info("Attempting AI generation with model: {}", cleanModel);

                String response = restClient.post()
                        .uri(url)
                        .header("x-goog-api-key", trimmedKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requestBody)
                        .retrieve()
                        .body(String.class);

                JsonNode root = objectMapper.readTree(response);
                JsonNode candidates = root.path("candidates");
                if (!candidates.isArray() || candidates.isEmpty()) {
                    throw new RuntimeException("No candidates returned by Gemini API");
                }
                String aiText = candidates.get(0)
                        .path("content").path("parts").path(0)
                        .path("text").asText();
                if (aiText.isBlank()) {
                    throw new RuntimeException("Empty text returned by Gemini API");
                }

                log.info("Success! AI response received from model: {}", cleanModel);
                return aiText; // Success! Return immediately

            } catch (Exception e) {
                log.warn("Model '{}' was busy or unavailable ({}). Auto-failing over to next model...", cleanModel, e.getMessage());
            }
        }

        // If ALL models in the cascade failed
        throw new RuntimeException("All candidate Gemini models were unavailable or busy.");
    }
}