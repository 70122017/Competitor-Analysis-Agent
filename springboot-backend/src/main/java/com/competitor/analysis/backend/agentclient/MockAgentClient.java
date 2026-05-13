package com.competitor.analysis.backend.agentclient;

public class MockAgentClient implements AgentClient {

    @Override
    public String mode() {
        return "mock";
    }

    @Override
    public AgentClientResult run(AgentRunRequest request) {
        return AgentClientResult.accepted("MockAgentClient accepted task run");
    }

    @Override
    public AgentClientResult retry(AgentRunRequest request) {
        return AgentClientResult.accepted("MockAgentClient accepted task retry");
    }
}
