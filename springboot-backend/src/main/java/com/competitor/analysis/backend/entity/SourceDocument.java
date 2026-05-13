package com.competitor.analysis.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;

@Getter
@Setter
@Entity
@DynamicInsert
@Table(name = "source_document")
public class SourceDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "source_document_id", nullable = false)
    private UUID sourceDocumentId;

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(name = "run_id")
    private UUID runId;

    @Column(name = "title", length = 500)
    private String title;

    @Column(name = "url", columnDefinition = "text")
    private String url;

    @Column(name = "domain", length = 255)
    private String domain;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 30)
    private SourceType sourceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "crawl_status", nullable = false, length = 50)
    private CrawlStatus crawlStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "fetch_status", nullable = false, length = 50)
    private CrawlStatus fetchStatus;

    @Column(name = "content_hash", length = 100)
    private String contentHash;

    @Column(name = "canonical_url", columnDefinition = "text")
    private String canonicalUrl;

    @Column(name = "reliability_score", precision = 4, scale = 3)
    private BigDecimal reliabilityScore;

    @Column(name = "clean_quality_score", precision = 4, scale = 3)
    private BigDecimal cleanQualityScore;

    @Column(name = "content_summary", columnDefinition = "text")
    private String contentSummary;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "fetched_at")
    private Instant fetchedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
