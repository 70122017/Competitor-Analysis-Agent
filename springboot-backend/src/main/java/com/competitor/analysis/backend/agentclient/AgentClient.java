package com.competitor.analysis.backend.agentclient;

public interface AgentClient {

    String mode();

    AgentClientResult run(AgentRunRequest request);

    AgentClientResult retry(AgentRunRequest request);
}
