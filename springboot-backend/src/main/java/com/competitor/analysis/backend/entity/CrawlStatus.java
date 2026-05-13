package com.competitor.analysis.backend.entity;

public enum CrawlStatus {
    PENDING,
    FETCHED,
    FAILED,
    BLOCKED_BY_ROBOTS,
    BLOCKED_BY_LOGIN,
    BLOCKED_BY_CAPTCHA,
    BLOCKED_BY_PAYWALL,
    RATE_LIMITED,
    UNSUPPORTED_CONTENT_TYPE
}
