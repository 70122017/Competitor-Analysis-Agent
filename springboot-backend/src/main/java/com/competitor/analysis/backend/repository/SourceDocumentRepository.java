package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.SourceDocument;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceDocumentRepository extends JpaRepository<SourceDocument, UUID> {

    List<SourceDocument> findByTaskId(UUID taskId);

    Optional<SourceDocument> findFirstByTaskIdAndCanonicalUrlAndContentHash(UUID taskId, String canonicalUrl, String contentHash);
}
