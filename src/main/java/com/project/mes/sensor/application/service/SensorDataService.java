package com.project.mes.sensor.application.service;

import com.project.mes.common.exception.CommonErrorCode;
import com.project.mes.common.exception.CustomException;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import com.project.mes.sensor.domain.entity.SensorData;
import com.project.mes.sensor.infrastructure.repository.SensorDataRepository;
import com.project.mes.sensor.presentation.response.SensorDataResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SensorDataService {

    private final SensorDataRepository sensorDataRepository;
    private final EquipmentRepository equipmentRepository;

    private static final int RECENT_SENSOR_LIMIT = 100;

    public List<SensorDataResponse> getSensorData(Long equipmentId) {

        if (!equipmentRepository.existsById(equipmentId)) {
            throw new CustomException(CommonErrorCode.NOT_FOUND);
        }

        Pageable pageable = PageRequest.of(0, RECENT_SENSOR_LIMIT);

        return  sensorDataRepository
                .findByEquipment_IdOrderByMeasuredAtDescIdDesc(equipmentId, pageable)
                .stream()
                .sorted(Comparator.comparing(SensorData::getMeasuredAt)
                        .thenComparing(SensorData::getId))
                .map(SensorDataResponse::from)
                .toList();

    }
    public List<SensorDataResponse> getSensorData(Long equipmentId, LocalDateTime from, LocalDateTime to) {
        return sensorDataRepository.findByEquipment_IdAndMeasuredAtBetweenOrderByMeasuredAtAscIdAsc(
                        equipmentId, from, to
                ).stream()
                .map(SensorDataResponse::from)
                .toList();
    }

    public List<SensorDataResponse> getPendingAnalysisData(Long equipmentId, LocalDateTime asOf, int limit) {
        return sensorDataRepository.findPendingAnalysis(equipmentId, asOf, PageRequest.of(0, limit))
                .stream()
                .map(SensorDataResponse::from)
                .toList();
    }
}
