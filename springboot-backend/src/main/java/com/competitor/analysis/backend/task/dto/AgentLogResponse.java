package com.competitor.analysis.backend.task.dto;

import com.competitor.analysis.backend.entity.StepStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AgentLogResponse(List<AgentLogItem> items) {

    public record AgentLogItem(
            @JsonProperty("step_log_id") UUID stepLogId,
            @JsonProperty("run_id") UUID runId,
            @JsonProperty("trace_id") String traceId,
            @JsonProperty("attempt_no") Integer attemptNo,
            @JsonProperty("node_name") String nodeName,
            StepStatus status,
            String message,
            @JsonProperty("prompt_tokens") Integer promptTokens,
            @JsonProperty("completion_tokens") Integer completionTokens,
            @JsonProperty("total_tokens") Integer totalTokens,
            @JsonProperty("prompt_version") String promptVersion,
            @JsonProperty("model_name") String modelName,
            @JsonProperty("estimated_cost_usd") BigDecimal estimatedCostUsd,
            @JsonProperty("error_code") String errorCode,
            @JsonProperty("error_message") String errorMessage,
            @JsonProperty("started_at") Instant startedAt,
            @JsonProperty("ended_at") Instant endedAt
    ) {
    }
}
