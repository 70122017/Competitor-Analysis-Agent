package com.competitor.analysis.backend.agentclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AgentClientProperties.class)
public class AgentClientConfiguration {

    @Bean
    public AgentClient agentClient(AgentClientProperties properties, ObjectMapper objectMapper) {
        if ("http".equalsIgnoreCase(properties.clientMode())) {
            HttpClient httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(properties.timeoutSeconds()))
                    .build();
            return new HttpAgentClient(properties, objectMapper, httpClient);
        }
        return new MockAgentClient();
    }
}
