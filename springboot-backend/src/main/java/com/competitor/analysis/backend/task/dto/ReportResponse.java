package com.competitor.analysis.backend.task.dto;

import com.competitor.analysis.backend.entity.ReportFormat;
import com.competitor.analysis.backend.entity.ReportStatus;
import com.competitor.analysis.backend.entity.ReportType;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ReportResponse(
        @JsonProperty("report_id") UUID reportId,
        @JsonProperty("task_id") UUID taskId,
        @JsonProperty("run_id") UUID runId,
        Integer version,
        @JsonProperty("is_active") Boolean active,
        @JsonProperty("report_type") ReportType reportType,
        ReportStatus status,
        ReportFormat format,
        String title,
        String summary,
        String content,
        @JsonProperty("review_score") BigDecimal reviewScore,
        @JsonProperty("created_at") Instant createdAt
) {
}
