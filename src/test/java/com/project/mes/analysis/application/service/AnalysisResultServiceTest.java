package com.project.mes.analysis.application.service;

import com.project.mes.analysis.presentation.response.AnalysisResponse;
import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import com.project.mes.sensor.domain.entity.SensorData;
import com.project.mes.sensor.infrastructure.repository.SensorDataRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "analysis.scheduling.enabled=false")
@Transactional
class AnalysisResultServiceTest {

    @Autowired
    private AnalysisResultService analysisResultService;
    @Autowired
    private EquipmentRepository equipmentRepository;
    @Autowired
    private SensorDataRepository sensorDataRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 재분석하면_측정별_결과와_최근_스냅샷을_갱신한다() {
        // given
        Equipment equipment = equipmentRepository.save(new Equipment(
                "TEST-" + UUID.randomUUID().toString().substring(0, 8), "분석 테스트 설비"
        ));
        LocalDateTime measuredAt = LocalDateTime.of(2026, 1, 1, 9, 0);
        List<SensorData> sensors = sensorDataRepository.saveAllAndFlush(IntStream.range(0, 100)
                .mapToObj(index -> new SensorData(equipment, 5.0, 3.0, 0.6, 40.0, true,
                        measuredAt.plusSeconds(index)))
                .toList());

        // when
        analysisResultService.save(response(equipment.getId(), sensors, false));
        entityManager.flush();
        entityManager.clear();
        analysisResultService.save(response(equipment.getId(), sensors, true));
        entityManager.flush();
        entityManager.clear();

        // then
        Number count = jdbcTemplate.queryForObject("""
                select count(*) from anomaly_result result
                join sensor_data sensor on sensor.id = result.sensor_data_id
                where sensor.equipment_id = ?
                """, Long.class, equipment.getId());
        assertThat(count).isEqualTo(100L);
        assertThat(jdbcTemplate.queryForObject(
                "select ml_anomaly from anomaly_result where sensor_data_id = ?", Boolean.class, sensors.get(0).getId()
        )).isTrue();
        assertThat(analysisResultService.latest(equipment.getId()).result().anomalies())
                .hasSize(100)
                .allMatch(AnalysisResponse.Anomaly::mlAnomaly);
    }

    private AnalysisResponse response(Long equipmentId, List<SensorData> sensors, boolean mlAnomaly) {
        List<AnalysisResponse.Anomaly> anomalies = sensors.stream()
                .map(sensor -> new AnalysisResponse.Anomaly(sensor.getId(), sensor.getMeasuredAt(), true, true,
                        List.of("vibration"), mlAnomaly, mlAnomaly ? 0.1 : -0.1))
                .toList();
        AnalysisResponse.SensorStatistics statistics = new AnalysisResponse.SensorStatistics(0, 0, 0.0);
        AnalysisResponse.ConfusionMatrix rule = new AnalysisResponse.ConfusionMatrix(100, 0, 0, 0);
        AnalysisResponse.ConfusionMatrix ml = mlAnomaly ? rule : new AnalysisResponse.ConfusionMatrix(0, 0, 0, 100);
        return new AnalysisResponse(equipmentId, sensors.size(), 99, statistics, statistics, statistics, statistics,
                anomalies, new AnalysisResponse.Comparison(rule, ml), Map.of());
    }
}
