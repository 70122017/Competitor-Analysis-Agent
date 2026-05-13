package com.competitor.analysis.backend.agentclient;

public record AgentClientResult(
        boolean accepted,
        String message
) {

    public static AgentClientResult accepted(String message) {
        return new AgentClientResult(true, message);
    }
}
