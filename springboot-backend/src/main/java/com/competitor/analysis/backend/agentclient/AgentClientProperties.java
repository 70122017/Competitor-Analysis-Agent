package com.competitor.analysis.backend.agentclient;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.agent")
public record AgentClientProperties(
        String serviceUrl,
        String clientMode,
        int timeoutSeconds
) {
}
