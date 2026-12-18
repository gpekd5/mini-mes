package com.project.mes.simulation.infrastructure.scheduler;

import com.project.mes.simulation.application.service.SimulationService;
import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import com.project.mes.workorder.infrastructure.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// 실제 설비가 없는 가상 환경이므로 Scheduler를 통해
// 생산 및 센서 데이터를 주기적으로 생성하고 수집하도록 구성
// 실제 제조 환경에서는 설비 통신, 파일 수집, DB 연동 등의 방식으로 대체 가능
@Component
@RequiredArgsConstructor
public class SimulationScheduler {

    private final WorkOrderRepository workOrderRepository;
    private final SimulationService simulationService;

    @Scheduled(fixedDelay = 5000)
    public void generateProduction() {

        for (Long id : workOrderRepository.findIdsByStatus(WorkOrderStatus.RUNNING)) {
            simulationService.generateProduction(id);
        }
    }

    @Scheduled(fixedDelay = 1000)
    public void generateSensorData() {

        for (Long id : workOrderRepository.findIdsByStatus(WorkOrderStatus.RUNNING)) {
            simulationService.generateSensorData(id);
        }
    }
}
