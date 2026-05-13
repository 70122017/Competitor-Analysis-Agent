package com.competitor.analysis.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;

@Getter
@Setter
@Entity
@DynamicInsert
@Table(name = "report_citation")
public class ReportCitation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "citation_id", nullable = false)
    private UUID citationId;

    @Column(name = "report_id", nullable = false)
    private UUID reportId;

    @Column(name = "report_version", nullable = false)
    private Integer reportVersion;

    @Column(name = "source_document_id", nullable = false)
    private UUID sourceDocumentId;

    @Column(name = "source_chunk_id", nullable = false)
    private UUID sourceChunkId;

    @Column(name = "extracted_fact_id")
    private UUID extractedFactId;

    @Column(name = "section_key", nullable = false, length = 100)
    private String sectionKey;

    @Column(name = "quote", columnDefinition = "text")
    private String quote;

    @Column(name = "url", columnDefinition = "text")
    private String url;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
