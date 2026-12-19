package com.project.mes.simulation.application.service;

import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.product.domain.entity.Product;
import com.project.mes.production.domain.entity.ProductionRecord;
import com.project.mes.sensor.domain.entity.SensorData;
import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class SimulationDataGenerator {

    private static final double DEFECT_RATE = 0.1;
    private static final double ANOMALY_RATE = 0.02;
    private static final int ANOMALY_DURATION = 20;

    public ProductionRecord generateProduction(WorkOrder workOrder, LocalDateTime now) {

        Product product = workOrder.getProduct();

        double voltage = random(product.getVoltageMin(), product.getVoltageMax());
        double current = random(product.getCurrentMin(), product.getCurrentMax());

        // 일정 확률로 제품 검사 허용 범위 벗어나는 측정값 생성
        if (random(0, 1) < DEFECT_RATE) {
            voltage = product.getVoltageMax() + random(0.1, 0.5);
        }

        return ProductionRecord.create(workOrder, voltage, current, now);

    }

    public SensorData generateSensorData(Equipment equipment, int step, LocalDateTime now) {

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

        return new SensorData(equipment, motorCurrent, vibration, airPressure, temperature, actualAnomaly, now);
    }

    private static double random(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    public int nextAnomalyStep(int step) {

        if (step >= ANOMALY_DURATION) {
            return 0;
        }

        if (step > 0) {
            return step + 1;
        }

        if (random(0, 1) < ANOMALY_RATE) {
            return 1;
        }

        return 0;
    }
}
