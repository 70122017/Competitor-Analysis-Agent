package com.competitor.analysis.backend.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        @JsonProperty("error_code") String errorCode,
        String message,
        Map<String, Object> details
) {
}
