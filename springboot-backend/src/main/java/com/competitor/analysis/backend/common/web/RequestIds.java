package com.competitor.analysis.backend.common.web;

import jakarta.servlet.http.HttpServletRequest;

public final class RequestIds {

    private RequestIds() {
    }

    public static String current(HttpServletRequest request) {
        Object value = request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE);
        return value == null ? "req_unknown" : value.toString();
    }
}
