package com.project.mes.analysis.infrastructure.repository;

import com.project.mes.analysis.domain.entity.AnalysisSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisSnapshotRepository extends JpaRepository<AnalysisSnapshot, Long> {
}
