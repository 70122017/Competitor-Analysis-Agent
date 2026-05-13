package com.competitor.analysis.backend.task.dto;

import com.competitor.analysis.backend.entity.TaskStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record TaskResponse(
        @JsonProperty("task_id") UUID taskId,
        String title,
        @JsonProperty("target_company") String targetCompany,
        List<String> competitors,
        String industry,
        String region,
        String language,
        String objective,
        TaskStatus status,
        @JsonProperty("latest_run_id") UUID latestRunId,
        Map<String, Object> options,
        @JsonProperty("created_by") String createdBy,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt
) {
}
