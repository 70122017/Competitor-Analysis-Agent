package com.competitor.analysis.backend.repository;

import com.competitor.analysis.backend.entity.TaskRun;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRunRepository extends JpaRepository<TaskRun, UUID> {

    List<TaskRun> findByTaskIdOrderByCreatedAtDesc(UUID taskId);
}
