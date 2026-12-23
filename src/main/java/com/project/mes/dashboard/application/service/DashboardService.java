package com.project.mes.dashboard.application.service;

import com.project.mes.dashboard.presentation.response.DashboardResponse;
import com.project.mes.dashboard.presentation.response.ProductionSummaryResponse;
import com.project.mes.equipment.application.service.EquipmentService;
import com.project.mes.equipment.presentation.response.EquipmentResponse;
import com.project.mes.production.domain.enums.InspectionResult;
import com.project.mes.production.infrastructure.repository.ProductionRecordRepository;
import com.project.mes.workorder.infrastructure.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final ProductionRecordRepository productionRecordRepository;
    private final WorkOrderRepository workOrderRepository;
    private final EquipmentService equipmentService;

    public ProductionSummaryResponse getProductionSummary(LocalDate date) {
        LocalDateTime startAt = date.atStartOfDay();
        LocalDateTime endAt = date.plusDays(1).atStartOfDay();

        long targetQuantity =
                workOrderRepository.sumTargetQuantityForPeriod(startAt, endAt);

        List<ProductionRecordRepository.InspectionCount> inspectionCounts =
                productionRecordRepository.countByInspectionResultForPeriod(startAt, endAt);

        long okQuantity = 0;
        long ngQuantity = 0;

        for (ProductionRecordRepository.InspectionCount count : inspectionCounts) {

            if (count.getInspectionResult() == InspectionResult.OK) {
                okQuantity = count.getQuantity();
            } else if (count.getInspectionResult() == InspectionResult.NG) {
                ngQuantity = count.getQuantity();
            }
        }

        return ProductionSummaryResponse.of(
                date,
                targetQuantity,
                okQuantity,
                ngQuantity
        );
    }

    public DashboardResponse getDashboard() {

        LocalDate today = LocalDate.now();

        ProductionSummaryResponse productionSummary = getProductionSummary(today);

        List<EquipmentResponse> equipments = equipmentService.getEquipments();

        return new DashboardResponse(productionSummary, equipments);
    }

}
