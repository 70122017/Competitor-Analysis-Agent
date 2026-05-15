package com.competitor.analysis.backend.internal;

import com.competitor.analysis.backend.common.error.BusinessException;
import com.competitor.analysis.backend.common.error.ErrorCode;
import com.competitor.analysis.backend.entity.AgentStateSnapshot;
import com.competitor.analysis.backend.entity.AgentStepLog;
import com.competitor.analysis.backend.entity.AnalysisTask;
import com.competitor.analysis.backend.entity.CrawlStatus;
import com.competitor.analysis.backend.entity.ExtractedFact;
import com.competitor.analysis.backend.entity.IdempotencyRecord;
import com.competitor.analysis.backend.entity.IdempotencyResourceType;
import com.competitor.analysis.backend.entity.ReportCitation;
import com.competitor.analysis.backend.entity.ReportEntity;
import com.competitor.analysis.backend.entity.RunStatus;
import com.competitor.analysis.backend.entity.SourceChunk;
import com.competitor.analysis.backend.entity.SourceDocument;
import com.competitor.analysis.backend.entity.StepStatus;
import com.competitor.analysis.backend.entity.TaskRun;
import com.competitor.analysis.backend.entity.TaskStatus;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.CallbackResponse;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.ChunksCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.CitationsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.FactsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.LogsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.ReportsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.SnapshotsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.SourcesCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.StatusCallbackRequest;
import com.competitor.analysis.backend.repository.AgentStateSnapshotRepository;
import com.competitor.analysis.backend.repository.AgentStepLogRepository;
import com.competitor.analysis.backend.repository.AnalysisTaskRepository;
import com.competitor.analysis.backend.repository.ExtractedFactRepository;
import com.competitor.analysis.backend.repository.IdempotencyRecordRepository;
import com.competitor.analysis.backend.repository.ReportCitationRepository;
import com.competitor.analysis.backend.repository.ReportRepository;
import com.competitor.analysis.backend.repository.SourceChunkRepository;
import com.competitor.analysis.backend.repository.SourceDocumentRepository;
import com.competitor.analysis.backend.repository.TaskRunRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InternalCallbackService {

    private final AnalysisTaskRepository analysisTaskRepository;
    private final TaskRunRepository taskRunRepository;
    private final AgentStepLogRepository agentStepLogRepository;
    private final SourceDocumentRepository sourceDocumentRepository;
    private final SourceChunkRepository sourceChunkRepository;
    private final ExtractedFactRepository extractedFactRepository;
    private final ReportRepository reportRepository;
    private final ReportCitationRepository reportCitationRepository;
    private final AgentStateSnapshotRepository agentStateSnapshotRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public CallbackResponse updateStatus(UUID taskId, StatusCallbackRequest request) {
        return executeOnce("status", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.TASK_RUN, () -> {
            AnalysisTask task = findTask(taskId);
            TaskRun run = findRun(request.runId());
            TaskStatus taskStatus = parseEnum(TaskStatus.class, request.status());
            task.setStatus(taskStatus);
            task.setUpdatedAt(Instant.now());
            analysisTaskRepository.save(task);

            run.setStatus(toRunStatus(taskStatus));
            run.setCurrentNode(request.currentNode());
            run.setFailedNode(request.failedNode());
            run.setErrorCode(request.errorCode());
            run.setErrorMessage(request.errorMessage());
            if (run.getStatus() == RunStatus.SUCCEEDED || run.getStatus() == RunStatus.FAILED || run.getStatus() == RunStatus.CANCELLED) {
                run.setEndedAt(Instant.now());
            }
            taskRunRepository.save(run);
            return 1;
        });
    }

    @Transactional
    public CallbackResponse writeLogs(UUID taskId, LogsCallbackRequest request) {
        return executeOnce("logs", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.EVIDENCE_BATCH, () -> {
            findTask(taskId);
            request.items().forEach(item -> {
                AgentStepLog log = new AgentStepLog();
                log.setTaskId(taskId);
                log.setRunId(request.runId());
                log.setTraceId(request.traceId());
                log.setNodeName(item.nodeName());
                log.setAttemptNo(item.attemptNo() == null ? 1 : item.attemptNo());
                log.setStatus(item.status());
                log.setMessage(item.message());
                log.setInputRef(item.inputRef());
                log.setOutputRef(item.outputRef());
                log.setTokenUsage(writeJson(item.tokenUsage()));
                log.setPromptTokens(item.promptTokens());
                log.setCompletionTokens(item.completionTokens());
                log.setTotalTokens(item.totalTokens());
                log.setPromptVersion(item.promptVersion());
                log.setModelName(item.modelName());
                log.setValidationErrors(writeJson(item.validationErrors()));
                log.setEstimatedCostUsd(item.estimatedCostUsd());
                log.setErrorCode(item.errorCode());
                log.setErrorMessage(item.errorMessage());
                log.setStartedAt(item.startedAt() == null ? Instant.now() : item.startedAt());
                log.setEndedAt(item.endedAt());
                agentStepLogRepository.save(log);
            });
            return request.items().size();
        });
    }

    @Transactional
    public CallbackResponse upsertSources(UUID taskId, SourcesCallbackRequest request) {
        return executeOnce("sources", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.EVIDENCE_BATCH, () -> {
            findTask(taskId);
            request.items().forEach(item -> {
                SourceDocument document = sourceDocumentRepository
                        .findFirstByTaskIdAndCanonicalUrlAndContentHash(taskId, item.canonicalUrl(), item.contentHash())
                        .orElseGet(SourceDocument::new);
                document.setTaskId(taskId);
                document.setRunId(request.runId());
                document.setTitle(item.title());
                document.setUrl(item.url());
                document.setCanonicalUrl(item.canonicalUrl());
                document.setDomain(item.domain());
                document.setSourceType(item.sourceType());
                document.setCrawlStatus(item.crawlStatus() == null ? CrawlStatus.FETCHED : item.crawlStatus());
                document.setFetchStatus(item.fetchStatus() == null ? CrawlStatus.FETCHED : item.fetchStatus());
                document.setContentHash(item.contentHash());
                document.setReliabilityScore(item.reliabilityScore());
                document.setCleanQualityScore(item.cleanQualityScore());
                document.setContentSummary(item.contentSummary());
                document.setPublishedAt(item.publishedAt());
                document.setFetchedAt(item.fetchedAt());
                if (document.getCreatedAt() == null) {
                    document.setCreatedAt(Instant.now());
                }
                sourceDocumentRepository.save(document);
            });
            return request.items().size();
        });
    }

    @Transactional
    public CallbackResponse upsertChunks(UUID taskId, ChunksCallbackRequest request) {
        return executeOnce("chunks", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.EVIDENCE_BATCH, () -> {
            findTask(taskId);
            request.items().forEach(item -> {
                SourceChunk chunk = sourceChunkRepository
                        .findFirstBySourceDocumentIdAndChunkIndex(item.sourceDocumentId(), item.chunkIndex())
                        .orElseGet(SourceChunk::new);
                chunk.setTaskId(taskId);
                chunk.setSourceDocumentId(item.sourceDocumentId());
                chunk.setSourceUrl(item.sourceUrl());
                chunk.setSourceTitle(item.sourceTitle());
                chunk.setSourceType(item.sourceType());
                chunk.setReliabilityScore(item.reliabilityScore());
                chunk.setChunkIndex(item.chunkIndex());
                chunk.setText(item.text());
                chunk.setTokenCount(item.tokenCount());
                chunk.setEmbeddingRef(item.embeddingRef());
                chunk.setMetadata(writeJson(item.metadata()));
                if (chunk.getCreatedAt() == null) {
                    chunk.setCreatedAt(Instant.now());
                }
                sourceChunkRepository.save(chunk);
            });
            return request.items().size();
        });
    }

    @Transactional
    public CallbackResponse writeFacts(UUID taskId, FactsCallbackRequest request) {
        return executeOnce("facts", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.EVIDENCE_BATCH, () -> {
            findTask(taskId);
            request.items().forEach(item -> {
                ExtractedFact fact = new ExtractedFact();
                fact.setTaskId(taskId);
                fact.setRunId(request.runId());
                fact.setSourceDocumentId(item.sourceDocumentId());
                fact.setSourceChunkId(item.sourceChunkId());
                fact.setFactType(item.factType());
                fact.setClaim(item.claim());
                fact.setMetricName(item.metricName());
                fact.setMetricValue(item.metricValue());
                fact.setMetricUnit(item.metricUnit());
                fact.setConfidence(item.confidence());
                fact.setExtractionPromptVersion(item.extractionPromptVersion());
                fact.setCreatedAt(Instant.now());
                extractedFactRepository.save(fact);
            });
            return request.items().size();
        });
    }

    @Transactional
    public CallbackResponse upsertReports(UUID taskId, ReportsCallbackRequest request) {
        return executeOnce("reports", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.REPORT, () -> {
            findTask(taskId);
            request.items().forEach(item -> {
                if (Boolean.TRUE.equals(item.active())) {
                    reportRepository.findFirstByTaskIdAndActiveTrueOrderByVersionDesc(taskId)
                            .ifPresent(existing -> {
                                existing.setActive(false);
                                reportRepository.save(existing);
                            });
                }
                ReportEntity report = reportRepository.findFirstByTaskIdAndVersion(taskId, item.version()).orElseGet(ReportEntity::new);
                report.setTaskId(taskId);
                report.setRunId(request.runId());
                report.setVersion(item.version());
                report.setActive(item.active());
                report.setReportType(item.reportType());
                report.setStatus(item.status());
                report.setFormat(item.format());
                report.setTitle(item.title());
                report.setSummary(item.summary());
                report.setContent(item.content());
                report.setReviewScore(item.reviewScore());
                if (report.getCreatedAt() == null) {
                    report.setCreatedAt(Instant.now());
                }
                reportRepository.save(report);
            });
            return request.items().size();
        });
    }

    @Transactional
    public CallbackResponse writeCitations(UUID taskId, CitationsCallbackRequest request) {
        return executeOnce("citations", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.REPORT, () -> {
            findTask(taskId);
            request.items().forEach(item -> {
                ReportCitation citation = new ReportCitation();
                citation.setReportId(item.reportId());
                citation.setReportVersion(item.reportVersion());
                citation.setSourceDocumentId(item.sourceDocumentId());
                citation.setSourceChunkId(item.sourceChunkId());
                citation.setExtractedFactId(item.extractedFactId());
                citation.setSectionKey(item.sectionKey());
                citation.setQuote(item.quote());
                citation.setUrl(item.url());
                citation.setCreatedAt(Instant.now());
                reportCitationRepository.save(citation);
            });
            return request.items().size();
        });
    }

    @Transactional
    public CallbackResponse writeSnapshots(UUID taskId, SnapshotsCallbackRequest request) {
        return executeOnce("snapshots", taskId, request.requestId(), request.runId(), request, IdempotencyResourceType.EVIDENCE_BATCH, () -> {
            findTask(taskId);
            request.items().forEach(item -> {
                AgentStateSnapshot snapshot = new AgentStateSnapshot();
                snapshot.setTaskId(taskId);
                snapshot.setRunId(request.runId());
                snapshot.setNodeName(item.nodeName());
                snapshot.setStateVersion(item.stateVersion());
                snapshot.setStateJson(writeJson(item.stateJson()));
                snapshot.setCreatedAt(Instant.now());
                agentStateSnapshotRepository.save(snapshot);
            });
            return request.items().size();
        });
    }

    private CallbackResponse executeOnce(
            String endpoint,
            UUID taskId,
            String requestId,
            UUID runId,
            Object request,
            IdempotencyResourceType resourceType,
            Supplier<Integer> operation
    ) {
        String key = endpoint + ":" + taskId + ":" + requestId;
        if (idempotencyRecordRepository.existsById(key)) {
            return new CallbackResponse(true, true, 0);
        }
        int count = operation.get();
        saveIdempotency(key, requestId, request, resourceType, runId);
        return new CallbackResponse(true, false, count);
    }

    private AnalysisTask findTask(UUID taskId) {
        return analysisTaskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND, "analysis task not found", Map.of("task_id", taskId)));
    }

    private TaskRun findRun(UUID runId) {
        return taskRunRepository.findById(runId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RUN_NOT_FOUND, "task run not found", Map.of("run_id", runId)));
    }

    private RunStatus toRunStatus(TaskStatus taskStatus) {
        return switch (taskStatus) {
            case SUCCEEDED -> RunStatus.SUCCEEDED;
            case FAILED, AGENT_SERVICE_UNAVAILABLE -> RunStatus.FAILED;
            case CANCELLED -> RunStatus.CANCELLED;
            case RUNNING -> RunStatus.RUNNING;
            default -> RunStatus.QUEUED;
        };
    }

    private <T extends Enum<T>> T parseEnum(Class<T> type, String value) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "invalid enum value", Map.of("value", value));
        }
    }

    private void saveIdempotency(String key, String requestId, Object request, IdempotencyResourceType resourceType, UUID resourceId) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setIdempotencyKey(key);
        record.setRequestId(requestId);
        record.setRequestHash("sha256:" + sha256(writeJson(request)));
        record.setResourceType(resourceType);
        record.setResourceId(resourceId);
        record.setResponseJson("{\"accepted\":true}");
        record.setCreatedAt(Instant.now());
        record.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        idempotencyRecordRepository.save(record);
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "invalid json value");
        }
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
