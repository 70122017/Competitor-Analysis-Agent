package com.competitor.analysis.backend.task.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CitationResponse(List<CitationItem> items) {

    public record CitationItem(
            @JsonProperty("citation_id") UUID citationId,
            @JsonProperty("report_id") UUID reportId,
            @JsonProperty("report_version") Integer reportVersion,
            @JsonProperty("source_document_id") UUID sourceDocumentId,
            @JsonProperty("source_chunk_id") UUID sourceChunkId,
            @JsonProperty("extracted_fact_id") UUID extractedFactId,
            @JsonProperty("section_key") String sectionKey,
            String quote,
            String url,
            @JsonProperty("created_at") Instant createdAt
    ) {
    }
}
