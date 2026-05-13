package com.competitor.analysis.backend.health;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record HealthResponse(
        String status,
        String service,
        @JsonProperty("checked_at") Instant checkedAt
) {
}
