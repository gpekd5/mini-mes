package com.project.mes.simulation.application.service;

import com.project.mes.product.domain.entity.Product;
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

    private static final double DEFECT_RATE = 0.1; // 가상 불량 발생 확률 10% 고정
    private static final double ANOMALY_RATE = 0.02;
    private static final double ANOMALY_DURATION = 20;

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

        Product product = workOrder.getProduct();

        double voltage = random(product.getVoltageMin(), product.getVoltageMax());
        double current = random(product.getCurrentMin(), product.getCurrentMax());

        // 일정 확률로 제품 검사 허용 범위 벗어나는 측정값 생성
        if (random(0, 1) < DEFECT_RATE) {
            voltage = product.getVoltageMax() + random(0.1, 0.5);
        }

        ProductionRecord record = ProductionRecord.create(workOrder, voltage, current, now);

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

        double motorCurrent = random(4.5, 5.5);
        double vibration = random(1.0, 2.0);
        double airPressure = random(0.55, 0.65);
        double temperature = random(35.0, 45.0);

        boolean actualAnomaly = step > 0;

        // 이상 진행 단계에 따라 센서 측정값의 변화량 적용
        if (actualAnomaly) {
            motorCurrent += step * 0.15;
            vibration += random(-0.5, step * 0.2);
            airPressure -= step * 0.012;
            temperature += step * 1.2;
        }

        SensorData sensorData = new SensorData(
                workOrder.getEquipment(),
                motorCurrent,
                vibration,
                airPressure,
                temperature,
                actualAnomaly,
                LocalDateTime.now()
        );

        sensorDataRepository.save(sensorData);
    }

    // 지정된 범위의 실수 난수 생성
    private static double random(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    private int nextAnomalyStep(Long equipmentId) {

        int step = anomalySteps.getOrDefault(equipmentId, 0);

        if (step >= ANOMALY_DURATION) {
            step = 0;
        } else if (step > 0) {
            step++;
        } else if (random(0, 1) < ANOMALY_RATE) {
            step = 1;
        }

        anomalySteps.put(equipmentId, step);

        return step;
    }
}
