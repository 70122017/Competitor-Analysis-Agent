package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.ExtractedFact;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtractedFactRepository extends JpaRepository<ExtractedFact, UUID> {

    List<ExtractedFact> findByTaskId(UUID taskId);
}
