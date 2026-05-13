package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.AgentStepLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentStepLogRepository extends JpaRepository<AgentStepLog, UUID> {

    List<AgentStepLog> findByRunIdOrderByStartedAtAsc(UUID runId);

    List<AgentStepLog> findByTaskIdOrderByStartedAtAsc(UUID taskId);
}
