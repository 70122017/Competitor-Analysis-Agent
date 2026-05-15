package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.SourceChunk;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceChunkRepository extends JpaRepository<SourceChunk, UUID> {

    List<SourceChunk> findBySourceDocumentIdOrderByChunkIndexAsc(UUID sourceDocumentId);

    Optional<SourceChunk> findFirstBySourceDocumentIdAndChunkIndex(UUID sourceDocumentId, Integer chunkIndex);
}
