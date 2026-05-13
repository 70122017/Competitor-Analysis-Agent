package com.competitor.analysis.backend.task;

import com.competitor.analysis.backend.common.error.BusinessException;
import com.competitor.analysis.backend.common.error.ErrorCode;
import com.competitor.analysis.backend.entity.AgentStepLog;
import com.competitor.analysis.backend.entity.AnalysisTask;
import com.competitor.analysis.backend.entity.CrawlStatus;
import com.competitor.analysis.backend.entity.ReportCitation;
import com.competitor.analysis.backend.entity.ReportEntity;
import com.competitor.analysis.backend.entity.SourceChunk;
import com.competitor.analysis.backend.entity.SourceDocument;
import com.competitor.analysis.backend.entity.SourceType;
import com.competitor.analysis.backend.entity.TaskStatus;
import com.competitor.analysis.backend.entity.TriggerType;
import com.competitor.analysis.backend.repository.AgentStepLogRepository;
import com.competitor.analysis.backend.repository.AnalysisTaskRepository;
import com.competitor.analysis.backend.repository.ReportCitationRepository;
import com.competitor.analysis.backend.repository.ReportRepository;
import com.competitor.analysis.backend.repository.SourceChunkRepository;
import com.competitor.analysis.backend.repository.SourceDocumentRepository;
import com.competitor.analysis.backend.task.dto.AgentLogResponse;
import com.competitor.analysis.backend.task.dto.CitationResponse;
import com.competitor.analysis.backend.task.dto.CreateTaskRequest;
import com.competitor.analysis.backend.task.dto.ManualSourceRequest;
import com.competitor.analysis.backend.task.dto.ManualSourceResponse;
import com.competitor.analysis.backend.task.dto.ReportResponse;
import com.competitor.analysis.backend.task.dto.SourceDocumentResponse;
import com.competitor.analysis.backend.task.dto.TaskListResponse;
import com.competitor.analysis.backend.task.dto.TaskResponse;
import com.competitor.analysis.backend.task.dto.TaskRunResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {
    };

    private final AnalysisTaskRepository analysisTaskRepository;
    private final SourceDocumentRepository sourceDocumentRepository;
    private final SourceChunkRepository sourceChunkRepository;
    private final AgentStepLogRepository agentStepLogRepository;
    private final ReportRepository reportRepository;
    private final ReportCitationRepository reportCitationRepository;
    private final MockAgentClient mockAgentClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        Instant now = Instant.now();
        AnalysisTask task = new AnalysisTask();
        task.setTitle(request.title());
        task.setTargetCompany(request.targetCompany());
        task.setCompetitors(writeJson(request.competitors()));
        task.setIndustry(request.industry());
        task.setRegion(request.region());
        task.setLanguage(request.language());
        task.setObjective(request.objective());
        task.setStatus(TaskStatus.PENDING);
        task.setOptions(writeJson(request.options() == null ? Map.of() : request.options()));
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        return toTaskResponse(analysisTaskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public TaskListResponse listTasks(int page, int pageSize) {
        int normalizedPage = Math.max(page, 1);
        int normalizedPageSize = Math.min(Math.max(pageSize, 1), 100);
        Page<AnalysisTask> result = analysisTaskRepository.findAllByOrderByCreatedAtDesc(
                PageRequest.of(normalizedPage - 1, normalizedPageSize)
        );
        return new TaskListResponse(
                result.getContent().stream().map(this::toTaskResponse).toList(),
                normalizedPage,
                normalizedPageSize,
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(UUID taskId) {
        return toTaskResponse(findTask(taskId));
    }

    @Transactional
    public TaskRunResponse startTask(UUID taskId) {
        AnalysisTask task = findTask(taskId);
        if (task.getStatus() == TaskStatus.RUNNING) {
            throw new BusinessException(ErrorCode.TASK_ALREADY_RUNNING);
        }
        if (task.getStatus() == TaskStatus.SUCCEEDED) {
            throw new BusinessException(ErrorCode.TASK_ALREADY_SUCCEEDED);
        }
        return mockAgentClient.start(task, 1, TriggerType.USER);
    }

    @Transactional
    public TaskRunResponse retryTask(UUID taskId) {
        AnalysisTask task = findTask(taskId);
        if (task.getStatus() != TaskStatus.FAILED) {
            throw new BusinessException(ErrorCode.TASK_RETRY_NOT_ALLOWED);
        }
        int attemptNo = agentStepLogRepository.findByTaskIdOrderByStartedAtAsc(taskId).stream()
                .map(AgentStepLog::getAttemptNo)
                .filter(value -> value != null)
                .max(Integer::compareTo)
                .orElse(0) + 1;
        return mockAgentClient.start(task, attemptNo, TriggerType.RETRY);
    }

    @Transactional(readOnly = true)
    public AgentLogResponse getLogs(UUID taskId) {
        findTask(taskId);
        List<AgentLogResponse.AgentLogItem> items = agentStepLogRepository.findByTaskIdOrderByStartedAtAsc(taskId).stream()
                .map(log -> new AgentLogResponse.AgentLogItem(
                        log.getStepLogId(),
                        log.getRunId(),
                        log.getTraceId(),
                        log.getAttemptNo(),
                        log.getNodeName(),
                        log.getStatus(),
                        log.getMessage(),
                        log.getPromptTokens(),
                        log.getCompletionTokens(),
                        log.getTotalTokens(),
                        log.getPromptVersion(),
                        log.getModelName(),
                        log.getEstimatedCostUsd(),
                        log.getErrorCode(),
                        log.getErrorMessage(),
                        log.getStartedAt(),
                        log.getEndedAt()
                ))
                .toList();
        return new AgentLogResponse(items);
    }

    @Transactional(readOnly = true)
    public SourceDocumentResponse getSources(UUID taskId) {
        findTask(taskId);
        List<SourceDocumentResponse.SourceDocumentItem> items = sourceDocumentRepository.findByTaskId(taskId).stream()
                .map(source -> new SourceDocumentResponse.SourceDocumentItem(
                        source.getSourceDocumentId(),
                        source.getTitle(),
                        source.getUrl(),
                        source.getCanonicalUrl(),
                        source.getDomain(),
                        source.getSourceType(),
                        source.getCrawlStatus(),
                        source.getFetchStatus(),
                        source.getContentHash(),
                        source.getReliabilityScore(),
                        source.getCleanQualityScore(),
                        source.getContentSummary(),
                        source.getPublishedAt(),
                        source.getFetchedAt(),
                        source.getCreatedAt()
                ))
                .toList();
        return new SourceDocumentResponse(items);
    }

    @Transactional(readOnly = true)
    public ReportResponse getActiveReport(UUID taskId) {
        findTask(taskId);
        ReportEntity report = reportRepository.findFirstByTaskIdAndActiveTrueOrderByVersionDesc(taskId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REPORT_NOT_FOUND));
        return toReportResponse(report);
    }

    @Transactional(readOnly = true)
    public CitationResponse getCitations(UUID taskId) {
        ReportEntity report = reportRepository.findFirstByTaskIdAndActiveTrueOrderByVersionDesc(taskId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REPORT_NOT_FOUND));
        List<CitationResponse.CitationItem> items = reportCitationRepository.findByReportIdOrderByCreatedAtAsc(report.getReportId())
                .stream()
                .map(this::toCitationItem)
                .toList();
        return new CitationResponse(items);
    }

    @Transactional
    public ManualSourceResponse addManualSource(UUID taskId, ManualSourceRequest request) {
        findTask(taskId);
        Instant now = Instant.now();

        SourceDocument document = new SourceDocument();
        document.setTaskId(taskId);
        document.setTitle(request.title());
        document.setSourceType(request.sourceType());
        document.setCrawlStatus(CrawlStatus.FETCHED);
        document.setFetchStatus(CrawlStatus.FETCHED);
        document.setContentHash("sha256:" + sha256(request.content()));
        document.setContentSummary(truncate(request.content(), 2000));
        document.setFetchedAt(now);
        document.setCreatedAt(now);
        SourceDocument savedDocument = sourceDocumentRepository.save(document);

        SourceChunk chunk = new SourceChunk();
        chunk.setSourceDocumentId(savedDocument.getSourceDocumentId());
        chunk.setTaskId(taskId);
        chunk.setSourceTitle(savedDocument.getTitle());
        chunk.setSourceType(request.sourceType());
        chunk.setChunkIndex(0);
        chunk.setText(request.content());
        chunk.setTokenCount(null);
        chunk.setMetadata("{}");
        chunk.setCreatedAt(now);
        SourceChunk savedChunk = sourceChunkRepository.save(chunk);

        return new ManualSourceResponse(taskId, savedDocument.getSourceDocumentId(), savedChunk.getSourceChunkId());
    }

    private AnalysisTask findTask(UUID taskId) {
        return analysisTaskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND, "analysis task not found", Map.of("task_id", taskId)));
    }

    private TaskResponse toTaskResponse(AnalysisTask task) {
        return new TaskResponse(
                task.getTaskId(),
                task.getTitle(),
                task.getTargetCompany(),
                readJson(task.getCompetitors(), STRING_LIST, List.of()),
                task.getIndustry(),
                task.getRegion(),
                task.getLanguage(),
                task.getObjective(),
                task.getStatus(),
                task.getLatestRunId(),
                readJson(task.getOptions(), MAP, Map.of()),
                task.getCreatedBy(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    private ReportResponse toReportResponse(ReportEntity report) {
        return new ReportResponse(
                report.getReportId(),
                report.getTaskId(),
                report.getRunId(),
                report.getVersion(),
                report.getActive(),
                report.getReportType(),
                report.getStatus(),
                report.getFormat(),
                report.getTitle(),
                report.getSummary(),
                report.getContent(),
                report.getReviewScore(),
                report.getCreatedAt()
        );
    }

    private CitationResponse.CitationItem toCitationItem(ReportCitation citation) {
        return new CitationResponse.CitationItem(
                citation.getCitationId(),
                citation.getReportId(),
                citation.getReportVersion(),
                citation.getSourceDocumentId(),
                citation.getSourceChunkId(),
                citation.getExtractedFactId(),
                citation.getSectionKey(),
                citation.getQuote(),
                citation.getUrl(),
                citation.getCreatedAt()
        );
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "invalid json value");
        }
    }

    private <T> T readJson(String value, TypeReference<T> type, T fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return objectMapper.readValue(value, type);
        } catch (JsonProcessingException exception) {
            return fallback;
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

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
