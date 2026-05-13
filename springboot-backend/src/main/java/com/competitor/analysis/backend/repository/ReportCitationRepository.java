package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.ReportCitation;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportCitationRepository extends JpaRepository<ReportCitation, UUID> {

    List<ReportCitation> findByReportIdOrderBySectionKeyAsc(UUID reportId);

    List<ReportCitation> findByReportIdOrderByCreatedAtAsc(UUID reportId);
}
