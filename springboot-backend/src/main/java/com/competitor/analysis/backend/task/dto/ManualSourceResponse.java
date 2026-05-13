package com.competitor.analysis.backend.task.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record ManualSourceResponse(
        @JsonProperty("task_id") UUID taskId,
        @JsonProperty("source_document_id") UUID sourceDocumentId,
        @JsonProperty("source_chunk_id") UUID sourceChunkId
) {
}
