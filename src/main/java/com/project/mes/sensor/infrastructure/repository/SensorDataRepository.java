package com.project.mes.sensor.infrastructure.repository;

import com.project.mes.sensor.domain.entity.SensorData;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    // 특정 설비의 최신 센서 데이터를 측정 시간 기준으로 조회
    List<SensorData> findByEquipment_IdOrderByMeasuredAtDescIdDesc(
            Long equipmentId,
            Pageable pageable
    );

    List<SensorData> findByEquipment_IdAndMeasuredAtBetweenOrderByMeasuredAtAscIdAsc(
            Long equipmentId, LocalDateTime from, LocalDateTime to
    );

    // 누락되었거나 늦게 커밋된 측정값도 다음 분석에서 다시 조회할 수 있다.
    @Query("""
            select sensor from SensorData sensor
            where sensor.equipment.id = :equipmentId and sensor.measuredAt <= :asOf
              and not exists (
                  select 1 from AnomalyResult result where result.sensorData.id = sensor.id
              )
            order by sensor.id
            """)
    List<SensorData> findPendingAnalysis(Long equipmentId, LocalDateTime asOf, Pageable pageable);
}
