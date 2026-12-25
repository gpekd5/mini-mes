package com.project.mes.analysis.application.service;

import com.project.mes.analysis.domain.entity.AnalysisSnapshot;
import com.project.mes.analysis.infrastructure.repository.AnalysisSnapshotRepository;
import com.project.mes.analysis.presentation.response.AnalysisResponse;
import com.project.mes.analysis.presentation.response.RecentAnalysisResponse;
import com.project.mes.common.exception.CommonErrorCode;
import com.project.mes.common.exception.CustomException;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalysisResultService {

    private static final int RECENT_RESULT_LIMIT = 100;
    private static final String UPSERT_RESULT = """
            insert into anomaly_result (sensor_data_id, rule_anomaly, ml_anomaly, anomaly_score, analyzed_at)
            values (?, ?, ?, ?, ?) as incoming
            on duplicate key update rule_anomaly = incoming.rule_anomaly, ml_anomaly = incoming.ml_anomaly,
                anomaly_score = incoming.anomaly_score, analyzed_at = incoming.analyzed_at
            """;

    private final JdbcTemplate jdbcTemplate;
    private final AnalysisSnapshotRepository snapshotRepository;
    private final EquipmentRepository equipmentRepository;
    private final JsonMapper jsonMapper;

    @Transactional
    public void save(AnalysisResponse response) {
        LocalDateTime analyzedAt = LocalDateTime.now();
        // 센서 ID의 UNIQUE 제약을 사용하여 재분석 시 행을 원자적으로 갱신한다.
        List<Object[]> rows = response.anomalies().stream()
                .map(anomaly -> new Object[]{
                        anomaly.sensorDataId(), anomaly.ruleAnomaly(), anomaly.mlAnomaly(),
                        anomaly.anomalyScore(), analyzedAt
                })
                .toList();
        jdbcTemplate.batchUpdate(UPSERT_RESULT, rows);

        List<AnalysisResponse.Anomaly> anomalies = response.anomalies();
        AnalysisResponse preview = new AnalysisResponse(
                response.equipmentId(), response.sampleCount(), response.durationSeconds(), response.motorCurrent(),
                response.vibration(), response.airPressure(), response.temperature(),
                anomalies.subList(Math.max(0, anomalies.size() - RECENT_RESULT_LIMIT), anomalies.size()),
                response.comparison(), response.conditions()
        );
        AnalysisSnapshot snapshot = snapshotRepository.findById(response.equipmentId())
                .orElseGet(() -> new AnalysisSnapshot(equipmentRepository.getReferenceById(response.equipmentId())));

        // 개별 판정과 최근 분석 스냅샷을 같은 트랜잭션에서 확정한다.
        snapshot.update(analyzedAt, jsonMapper.writeValueAsString(preview));
        snapshotRepository.save(snapshot);
    }

    @Transactional(readOnly = true)
    public RecentAnalysisResponse latest(Long equipmentId) {
        if (!equipmentRepository.existsById(equipmentId)) {
            throw new CustomException(CommonErrorCode.NOT_FOUND);
        }

        return snapshotRepository.findById(equipmentId)
                .map(snapshot -> new RecentAnalysisResponse(snapshot.getAnalyzedAt(),
                        jsonMapper.readValue(snapshot.getResultJson(), AnalysisResponse.class)))
                .orElse(null);
    }
}
