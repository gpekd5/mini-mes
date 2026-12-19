package com.project.mes.simulation.application.service;

import com.project.mes.production.domain.entity.ProductionRecord;
import com.project.mes.sensor.domain.entity.SensorData;
import com.project.mes.production.infrastructure.repository.ProductionRecordRepository;
import com.project.mes.sensor.infrastructure.repository.SensorDataRepository;
import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import com.project.mes.workorder.infrastructure.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class SimulationService {

    private final WorkOrderRepository workOrderRepository;
    private final ProductionRecordRepository productionRecordRepository;
    private final SensorDataRepository sensorDataRepository;
    private final SimulationDataGenerator simulationDataGenerator;

    // 설비별 이상 상태 진행 단계를 메모리에서 관리
    private final Map<Long, Integer> anomalySteps = new HashMap<>();

    @Transactional
    public void generateProduction(Long workOrderId) {

        WorkOrder workOrder = workOrderRepository.findByIdForUpdate(workOrderId).orElse(null);

        if (workOrder == null || workOrder.getStatus() != WorkOrderStatus.RUNNING) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        long producedQuantity = productionRecordRepository.countByWorkOrder_id(workOrder.getId());

        // 이미 목표 생산량에 도달했다면 추가 생산 방지
        if (producedQuantity >= workOrder.getTargetQuantity()) {
            workOrder.complete(now);
            return;
        }

        ProductionRecord record = simulationDataGenerator.generateProduction(workOrder, now);

        productionRecordRepository.save(record);

        // 마지막 생산 이력 저장과 작업 완료를 동일 트랜잭션에서 처리
        if (producedQuantity +1 >= workOrder.getTargetQuantity()) {
            workOrder.complete(now);
        }
    }

    @Transactional
    public void generateSensorData(Long workOrderId) {
        WorkOrder workOrder = workOrderRepository.findByIdForUpdate(workOrderId).orElse(null);

        if (workOrder == null || workOrder.getStatus() != WorkOrderStatus.RUNNING) {
            return;
        }

        Long equipmentId = workOrder.getEquipment().getId();

        int step = nextAnomalyStep(equipmentId);

        SensorData sensorData = simulationDataGenerator.generateSensorData(workOrder.getEquipment(), step, LocalDateTime.now());

        sensorDataRepository.save(sensorData);
    }

    // 지정된 범위의 실수 난수 생성
    private static double random(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    private int nextAnomalyStep(Long equipmentId) {

        int step = anomalySteps.getOrDefault(equipmentId, 0);

        step = simulationDataGenerator.nextAnomalyStep(step);

        anomalySteps.put(equipmentId, step);

        return step;
    }
}
