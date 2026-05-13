package com.competitor.analysis.backend.task.dto;

import com.competitor.analysis.backend.entity.CrawlStatus;
import com.competitor.analysis.backend.entity.SourceType;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SourceDocumentResponse(List<SourceDocumentItem> items) {

    public record SourceDocumentItem(
            @JsonProperty("source_document_id") UUID sourceDocumentId,
            String title,
            String url,
            @JsonProperty("canonical_url") String canonicalUrl,
            String domain,
            @JsonProperty("source_type") SourceType sourceType,
            @JsonProperty("crawl_status") CrawlStatus crawlStatus,
            @JsonProperty("fetch_status") CrawlStatus fetchStatus,
            @JsonProperty("content_hash") String contentHash,
            @JsonProperty("reliability_score") BigDecimal reliabilityScore,
            @JsonProperty("clean_quality_score") BigDecimal cleanQualityScore,
            @JsonProperty("content_summary") String contentSummary,
            @JsonProperty("published_at") Instant publishedAt,
            @JsonProperty("fetched_at") Instant fetchedAt,
            @JsonProperty("created_at") Instant createdAt
    ) {
    }
}
