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
@Table(name = "extracted_fact")
public class ExtractedFact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "extracted_fact_id", nullable = false)
    private UUID extractedFactId;

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(name = "run_id", nullable = false)
    private UUID runId;

    @Column(name = "source_document_id", nullable = false)
    private UUID sourceDocumentId;

    @Column(name = "source_chunk_id", nullable = false)
    private UUID sourceChunkId;

    @Enumerated(EnumType.STRING)
    @Column(name = "fact_type", nullable = false, length = 30)
    private FactType factType;

    @Column(name = "claim", nullable = false, columnDefinition = "text")
    private String claim;

    @Column(name = "metric_name", length = 120)
    private String metricName;

    @Column(name = "metric_value", precision = 18, scale = 6)
    private BigDecimal metricValue;

    @Column(name = "metric_unit", length = 50)
    private String metricUnit;

    @Column(name = "confidence", nullable = false, precision = 4, scale = 3)
    private BigDecimal confidence;

    @Column(name = "extraction_prompt_version", nullable = false, length = 40)
    private String extractionPromptVersion;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
