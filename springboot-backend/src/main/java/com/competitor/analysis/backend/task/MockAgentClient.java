package com.competitor.analysis.backend.task;

import com.competitor.analysis.backend.entity.AgentStepLog;
import com.competitor.analysis.backend.entity.AnalysisTask;
import com.competitor.analysis.backend.entity.LlmProvider;
import com.competitor.analysis.backend.entity.RunStatus;
import com.competitor.analysis.backend.entity.StepStatus;
import com.competitor.analysis.backend.entity.TaskRun;
import com.competitor.analysis.backend.entity.TaskStatus;
import com.competitor.analysis.backend.entity.TriggerType;
import com.competitor.analysis.backend.repository.AgentStepLogRepository;
import com.competitor.analysis.backend.repository.AnalysisTaskRepository;
import com.competitor.analysis.backend.repository.TaskRunRepository;
import com.competitor.analysis.backend.task.dto.TaskRunResponse;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MockAgentClient {

    private final TaskRunRepository taskRunRepository;
    private final AgentStepLogRepository agentStepLogRepository;
    private final AnalysisTaskRepository analysisTaskRepository;

    public TaskRunResponse start(AnalysisTask task, int attemptNo, TriggerType triggerType) {
        UUID traceId = UUID.randomUUID();
        Instant now = Instant.now();

        TaskRun run = new TaskRun();
        run.setTaskId(task.getTaskId());
        run.setStatus(RunStatus.RUNNING);
        run.setTriggerType(triggerType);
        run.setMockMode(true);
        run.setLlmProvider(LlmProvider.MOCK);
        run.setFallbackLlmProvider(LlmProvider.MOCK);
        run.setCurrentNode("mock_agent_start");
        run.setStartedAt(now);
        run.setCreatedAt(now);
        TaskRun savedRun = taskRunRepository.save(run);

        AgentStepLog log = new AgentStepLog();
        log.setRunId(savedRun.getRunId());
        log.setTaskId(task.getTaskId());
        log.setNodeName("mock_agent_start");
        log.setTraceId(traceId.toString());
        log.setAttemptNo(attemptNo);
        log.setStatus(StepStatus.STARTED);
        log.setMessage("MockAgentClient accepted task run");
        log.setPromptTokens(0);
        log.setCompletionTokens(0);
        log.setTotalTokens(0);
        log.setPromptVersion("mock.v1");
        log.setModelName("mock-agent");
        log.setStartedAt(now);
        agentStepLogRepository.save(log);

        task.setStatus(TaskStatus.RUNNING);
        task.setLatestRunId(savedRun.getRunId());
        task.setUpdatedAt(now);
        analysisTaskRepository.save(task);

        return new TaskRunResponse(task.getTaskId(), savedRun.getRunId(), traceId.toString(), attemptNo, savedRun.getStatus());
    }
}
