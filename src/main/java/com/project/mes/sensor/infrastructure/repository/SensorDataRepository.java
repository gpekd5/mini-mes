package com.project.mes.sensor.infrastructure.repository;

import com.project.mes.sensor.domain.entity.SensorData;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    // 특정 설비의 최신 센서 데이터를 측정 시간 기준으로 조회
    List<SensorData> findByEquipment_IdOrderByMeasuredAtDescIdDesc(
            Long equipmentId,
            Pageable pageable
    );

}
