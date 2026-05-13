package com.competitor.analysis.backend.task.dto;

import com.competitor.analysis.backend.entity.SourceType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ManualSourceRequest(
        @NotBlank String title,
        @JsonProperty("source_type") @NotNull SourceType sourceType,
        @NotBlank String content
) {
}
