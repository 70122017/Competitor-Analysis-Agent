package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.AnalysisTask;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisTaskRepository extends JpaRepository<AnalysisTask, UUID> {
}
