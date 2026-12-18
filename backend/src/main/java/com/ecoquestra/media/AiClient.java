package com.ecoquestra.media;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Component
public class AiClient {
    private final URI baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AiClient(@Value("${ai.service.url:http://localhost:8000}") String aiServiceUrl,
                    ObjectMapper objectMapper) {
        this.baseUrl = URI.create(aiServiceUrl);
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = objectMapper;
    }

    public String blurImage(String originalUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder(baseUrl.resolve("/blur"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            objectMapper.writeValueAsString(Map.of("url", originalUrl)),
                            StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode node = objectMapper.readTree(response.body());
                if (node.hasNonNull("blurred_url")) {
                    return node.get("blurred_url").asText();
                }
            }
        } catch (Exception ignored) {
        }
        return "/blurred/" + UUID.nameUUIDFromBytes(originalUrl.getBytes(StandardCharsets.UTF_8)) + ".jpg";
    }

    public int severityEstimate(String originalUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder(baseUrl.resolve("/severity"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            objectMapper.writeValueAsString(Map.of("url", originalUrl)),
                            StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode node = objectMapper.readTree(response.body());
                if (node.hasNonNull("severity")) {
                    return Math.max(0, Math.min(100, node.get("severity").asInt()));
                }
            }
        } catch (Exception ignored) {
        }
        return 50;
    }
}
