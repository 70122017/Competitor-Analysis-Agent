package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.AnalysisTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisTaskRepository extends JpaRepository<AnalysisTask, UUID> {

    Page<AnalysisTask> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
