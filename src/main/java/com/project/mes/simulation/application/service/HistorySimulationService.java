package com.project.mes.simulation.application.service;

import com.project.mes.common.exception.CommonErrorCode;
import com.project.mes.common.exception.CustomException;
import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import com.project.mes.product.domain.entity.Product;
import com.project.mes.product.infrastructure.repository.ProductRepository;
import com.project.mes.production.domain.entity.ProductionRecord;
import com.project.mes.production.infrastructure.repository.ProductionRecordRepository;
import com.project.mes.sensor.domain.entity.SensorData;
import com.project.mes.sensor.infrastructure.repository.SensorDataRepository;
import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.infrastructure.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistorySimulationService {

    private final WorkOrderRepository workOrderRepository;
    private final ProductionRecordRepository productionRecordRepository;
    private final SensorDataRepository sensorDataRepository;
    private final EquipmentRepository equipmentRepository;
    private final ProductRepository productRepository;
    private final SimulationDataGenerator simulationDataGenerator;

    private static final int HISTORY_DAYS = 7;
    private static final int RUNNING_MINUTES = 30;
    private static final int PRODUCTION_INTERVAL_SECONDS = 5;
    private static final int SENSOR_INTERVAL_SECONDS = 10;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void generateHistory() {
        List<Equipment> equipments = equipmentRepository.findAll(Sort.by("id"));
        List<Product> products = productRepository.findAll();

        // 설비 및 제품 존재 여부 확인
        if (equipments.isEmpty() || products.isEmpty()) {
            throw new IllegalStateException("등록된 설비 또는 제품이 없습니다.");
        }

        // 설비별 비관적 락 획득
        for (Equipment equipment : equipments) {
            equipmentRepository.findByIdForUpdate(equipment.getId())
                    .orElseThrow(() -> new CustomException(CommonErrorCode.NOT_FOUND));
        }

        LocalDate today = LocalDate.now();
        int productIndex = 0;

        for (int day = HISTORY_DAYS; day >= 1; day--) {
            LocalDateTime startAt = today.minusDays(day).atTime(9,0);

            for (Equipment equipment : equipments) {
                Product product = products.get(productIndex % products.size());
                productIndex++;

                if (workOrderRepository.existsByEquipment_IdAndStartedAt(equipment.getId(), startAt)) {
                    continue;
                }

                generateDailyHistory(equipment, product, startAt);


            }
        }


    }

    private void generateDailyHistory(Equipment equipment, Product product, LocalDateTime startAt) {
        int runningSeconds = RUNNING_MINUTES * 60;
        int targetQuantity = runningSeconds / PRODUCTION_INTERVAL_SECONDS;

        WorkOrder workOrder = WorkOrder.create(
                product,
                equipment,
                targetQuantity,
                startAt
        );

        workOrder.start(startAt);

        workOrderRepository.save(workOrder);

        for (int i = 1; i <= targetQuantity; i++) {
            LocalDateTime producedAt = startAt.plusSeconds((long) i * PRODUCTION_INTERVAL_SECONDS);

            ProductionRecord record = simulationDataGenerator.generateProduction(workOrder, producedAt);

            productionRecordRepository.save(record);
        }

        int sensorCount = runningSeconds / SENSOR_INTERVAL_SECONDS;
        int step = 0;

        for (int i = 1; i <= sensorCount; i++) {
            LocalDateTime measuredAt = startAt.plusSeconds((long) i * SENSOR_INTERVAL_SECONDS);

            step = simulationDataGenerator.nextAnomalyStep(step);

            SensorData sensorData = simulationDataGenerator.generateSensorData(equipment, step, measuredAt);

            sensorDataRepository.save(sensorData);
        }

        workOrder.complete(startAt.plusMinutes(RUNNING_MINUTES));
    }

}
