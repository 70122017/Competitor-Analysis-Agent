package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.ReportEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<ReportEntity, UUID> {

    Optional<ReportEntity> findFirstByTaskIdAndActiveTrueOrderByVersionDesc(UUID taskId);

    Optional<ReportEntity> findFirstByTaskIdAndVersion(UUID taskId, Integer version);
}
