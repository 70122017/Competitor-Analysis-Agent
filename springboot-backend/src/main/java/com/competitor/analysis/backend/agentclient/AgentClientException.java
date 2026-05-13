package com.competitor.analysis.backend.agentclient;

import com.competitor.analysis.backend.common.error.ErrorCode;

public class AgentClientException extends RuntimeException {

    private final ErrorCode errorCode;

    public AgentClientException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
