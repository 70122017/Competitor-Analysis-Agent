package com.competitor.analysis.backend.internal.dto;

import com.competitor.analysis.backend.entity.CrawlStatus;
import com.competitor.analysis.backend.entity.FactType;
import com.competitor.analysis.backend.entity.ReportFormat;
import com.competitor.analysis.backend.entity.ReportStatus;
import com.competitor.analysis.backend.entity.ReportType;
import com.competitor.analysis.backend.entity.SourceType;
import com.competitor.analysis.backend.entity.StepStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class InternalCallbackDtos {

    private InternalCallbackDtos() {
    }

    public record CallbackResponse(boolean accepted, boolean duplicate, int count) {
    }

    public record StatusCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @NotBlank String status,
            @JsonProperty("current_node") String currentNode,
            @JsonProperty("failed_node") String failedNode,
            @JsonProperty("error_code") String errorCode,
            @JsonProperty("error_message") String errorMessage
    ) {
    }

    public record LogsCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @Valid @NotEmpty List<LogItem> items
    ) {
    }

    public record LogItem(
            @JsonProperty("node_name") @NotBlank String nodeName,
            @JsonProperty("attempt_no") Integer attemptNo,
            @NotNull StepStatus status,
            String message,
            @JsonProperty("input_ref") String inputRef,
            @JsonProperty("output_ref") String outputRef,
            @JsonProperty("token_usage") Map<String, Object> tokenUsage,
            @JsonProperty("prompt_tokens") Integer promptTokens,
            @JsonProperty("completion_tokens") Integer completionTokens,
            @JsonProperty("total_tokens") Integer totalTokens,
            @JsonProperty("prompt_version") String promptVersion,
            @JsonProperty("model_name") String modelName,
            @JsonProperty("validation_errors") Map<String, Object> validationErrors,
            @JsonProperty("estimated_cost_usd") BigDecimal estimatedCostUsd,
            @JsonProperty("error_code") String errorCode,
            @JsonProperty("error_message") String errorMessage,
            @JsonProperty("started_at") Instant startedAt,
            @JsonProperty("ended_at") Instant endedAt
    ) {
    }

    public record SourcesCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @Valid @NotEmpty List<SourceItem> items
    ) {
    }

    public record SourceItem(
            String title,
            String url,
            @JsonProperty("canonical_url") @NotBlank String canonicalUrl,
            String domain,
            @JsonProperty("source_type") @NotNull SourceType sourceType,
            @JsonProperty("crawl_status") CrawlStatus crawlStatus,
            @JsonProperty("fetch_status") CrawlStatus fetchStatus,
            @JsonProperty("content_hash") @NotBlank String contentHash,
            @JsonProperty("reliability_score") BigDecimal reliabilityScore,
            @JsonProperty("clean_quality_score") BigDecimal cleanQualityScore,
            @JsonProperty("content_summary") String contentSummary,
            @JsonProperty("published_at") Instant publishedAt,
            @JsonProperty("fetched_at") Instant fetchedAt
    ) {
    }

    public record ChunksCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @Valid @NotEmpty List<ChunkItem> items
    ) {
    }

    public record ChunkItem(
            @JsonProperty("source_document_id") @NotNull UUID sourceDocumentId,
            @JsonProperty("source_url") String sourceUrl,
            @JsonProperty("source_title") String sourceTitle,
            @JsonProperty("source_type") @NotNull SourceType sourceType,
            @JsonProperty("reliability_score") BigDecimal reliabilityScore,
            @JsonProperty("chunk_index") @NotNull Integer chunkIndex,
            @NotBlank String text,
            @JsonProperty("token_count") Integer tokenCount,
            @JsonProperty("embedding_ref") String embeddingRef,
            Map<String, Object> metadata
    ) {
    }

    public record FactsCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @Valid @NotEmpty List<FactItem> items
    ) {
    }

    public record FactItem(
            @JsonProperty("source_document_id") @NotNull UUID sourceDocumentId,
            @JsonProperty("source_chunk_id") @NotNull UUID sourceChunkId,
            @JsonProperty("fact_type") @NotNull FactType factType,
            @NotBlank String claim,
            @JsonProperty("metric_name") String metricName,
            @JsonProperty("metric_value") BigDecimal metricValue,
            @JsonProperty("metric_unit") String metricUnit,
            @NotNull BigDecimal confidence,
            @JsonProperty("extraction_prompt_version") @NotBlank String extractionPromptVersion
    ) {
    }

    public record ReportsCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @Valid @NotEmpty List<ReportItem> items
    ) {
    }

    public record ReportItem(
            @NotNull Integer version,
            @JsonProperty("is_active") @NotNull Boolean active,
            @JsonProperty("report_type") @NotNull ReportType reportType,
            @NotNull ReportStatus status,
            @NotNull ReportFormat format,
            @NotBlank String title,
            String summary,
            @NotBlank String content,
            @JsonProperty("review_score") BigDecimal reviewScore
    ) {
    }

    public record CitationsCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @Valid @NotEmpty List<CitationItem> items
    ) {
    }

    public record CitationItem(
            @JsonProperty("report_id") @NotNull UUID reportId,
            @JsonProperty("report_version") @NotNull Integer reportVersion,
            @JsonProperty("source_document_id") @NotNull UUID sourceDocumentId,
            @JsonProperty("source_chunk_id") @NotNull UUID sourceChunkId,
            @JsonProperty("extracted_fact_id") UUID extractedFactId,
            @JsonProperty("section_key") @NotBlank String sectionKey,
            String quote,
            String url
    ) {
    }

    public record SnapshotsCallbackRequest(
            @JsonProperty("request_id") @NotBlank String requestId,
            @JsonProperty("run_id") @NotNull UUID runId,
            @JsonProperty("trace_id") @NotBlank String traceId,
            @Valid @NotEmpty List<SnapshotItem> items
    ) {
    }

    public record SnapshotItem(
            @JsonProperty("node_name") @NotBlank String nodeName,
            @JsonProperty("state_version") @NotBlank String stateVersion,
            @JsonProperty("state_json") @NotNull Map<String, Object> stateJson
    ) {
    }
}
