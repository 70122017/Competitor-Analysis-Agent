package com.competitor.analysis.backend.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record Result<T>(
        @JsonProperty("request_id") String requestId,
        T data,
        ApiError error
) {

    public static <T> Result<T> ok(String requestId, T data) {
        return new Result<>(requestId, data, null);
    }

    public static <T> Result<T> fail(String requestId, ApiError error) {
        return new Result<>(requestId, null, error);
    }
}
