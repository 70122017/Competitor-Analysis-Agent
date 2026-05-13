package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.IdempotencyRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, String> {

    Optional<IdempotencyRecord> findByRequestId(String requestId);
}
