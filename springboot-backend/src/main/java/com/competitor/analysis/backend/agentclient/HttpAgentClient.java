package com.competitor.analysis.backend.agentclient;

import com.competitor.analysis.backend.common.error.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

public class HttpAgentClient implements AgentClient {

    private final AgentClientProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public HttpAgentClient(AgentClientProperties properties, ObjectMapper objectMapper, HttpClient httpClient) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = httpClient;
    }

    @Override
    public String mode() {
        return "http";
    }

    @Override
    public AgentClientResult run(AgentRunRequest request) {
        return post("/agent/tasks/" + request.taskId() + "/run", request);
    }

    @Override
    public AgentClientResult retry(AgentRunRequest request) {
        return post("/agent/tasks/" + request.taskId() + "/retry", request);
    }

    private AgentClientResult post(String path, AgentRunRequest requestBody) {
        String body = writeJson(requestBody);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(normalizeBaseUrl(properties.serviceUrl()) + path))
                .timeout(Duration.ofSeconds(properties.timeoutSeconds()))
                .header("Content-Type", "application/json")
                .header("X-Request-Id", requestBody.traceId())
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return AgentClientResult.accepted("FastAPI accepted agent request");
            }
            throw new AgentClientException(
                    ErrorCode.AGENT_SERVICE_UNAVAILABLE,
                    "FastAPI returned HTTP " + response.statusCode()
            );
        } catch (IOException exception) {
            throw new AgentClientException(ErrorCode.AGENT_SERVICE_UNAVAILABLE, "FastAPI unavailable: " + exception.getMessage());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AgentClientException(ErrorCode.AGENT_SERVICE_UNAVAILABLE, "FastAPI call interrupted");
        } catch (IllegalArgumentException exception) {
            throw new AgentClientException(ErrorCode.AGENT_SERVICE_UNAVAILABLE, "Invalid AGENT_SERVICE_URL");
        }
    }

    private String writeJson(AgentRunRequest requestBody) {
        try {
            return objectMapper.writeValueAsString(requestBody);
        } catch (JsonProcessingException exception) {
            throw new AgentClientException(ErrorCode.INTERNAL_ERROR, "Failed to serialize agent request");
        }
    }

    private String normalizeBaseUrl(String baseUrl) {
        String effectiveBaseUrl = baseUrl == null || baseUrl.isBlank() ? "http://localhost:8000" : baseUrl;
        if (effectiveBaseUrl.endsWith("/")) {
            return effectiveBaseUrl.substring(0, effectiveBaseUrl.length() - 1);
        }
        return effectiveBaseUrl;
    }
}
