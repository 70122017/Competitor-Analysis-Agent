package com.competitor.analysis.backend.agentclient;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

public record AgentRunRequest(
        @JsonProperty("task_id") UUID taskId,
        @JsonProperty("run_id") UUID runId,
        @JsonProperty("trace_id") String traceId,
        @JsonProperty("competitor_a") String competitorA,
        @JsonProperty("competitor_b") String competitorB,
        String industry,
        @JsonProperty("target_market") String targetMarket,
        @JsonProperty("analysis_dimensions") List<String> analysisDimensions
) {
}
