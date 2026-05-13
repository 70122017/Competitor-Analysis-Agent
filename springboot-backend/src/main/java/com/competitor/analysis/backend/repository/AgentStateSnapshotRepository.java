package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.AgentStateSnapshot;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentStateSnapshotRepository extends JpaRepository<AgentStateSnapshot, UUID> {

    Optional<AgentStateSnapshot> findFirstByRunIdOrderByCreatedAtDesc(UUID runId);
}
