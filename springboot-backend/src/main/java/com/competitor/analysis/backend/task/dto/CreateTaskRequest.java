package com.competitor.analysis.backend.task.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

public record CreateTaskRequest(
        @NotBlank String title,
        @JsonProperty("target_company") @NotBlank String targetCompany,
        @NotEmpty List<String> competitors,
        String industry,
        String region,
        @NotBlank String language,
        @NotBlank String objective,
        Map<String, Object> options
) {
}
