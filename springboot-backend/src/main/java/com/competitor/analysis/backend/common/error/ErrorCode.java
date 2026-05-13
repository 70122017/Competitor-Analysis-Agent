package com.competitor.analysis.backend.common.error;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "request validation failed"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "unauthorized"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "forbidden"),
    TASK_NOT_FOUND(HttpStatus.NOT_FOUND, "analysis task not found"),
    RUN_NOT_FOUND(HttpStatus.NOT_FOUND, "task run not found"),
    REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "report not found"),
    TASK_ALREADY_RUNNING(HttpStatus.CONFLICT, "task is already running"),
    TASK_ALREADY_SUCCEEDED(HttpStatus.CONFLICT, "task already succeeded"),
    TASK_RETRY_NOT_ALLOWED(HttpStatus.CONFLICT, "only failed tasks can be retried"),
    IDEMPOTENCY_CONFLICT(HttpStatus.CONFLICT, "idempotency key conflict"),
    TASK_STATUS_CONFLICT(HttpStatus.CONFLICT, "task status conflict"),
    AGENT_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "agent service unavailable"),
    LLM_PROVIDER_ERROR(HttpStatus.BAD_GATEWAY, "llm provider error"),
    CRAWL_BLOCKED(HttpStatus.UNPROCESSABLE_ENTITY, "crawl blocked by policy"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "rate limited"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "internal server error");

    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
