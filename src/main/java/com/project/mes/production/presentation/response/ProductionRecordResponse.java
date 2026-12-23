package com.project.mes.production.presentation.response;

import com.project.mes.production.domain.entity.ProductionRecord;
import com.project.mes.production.domain.enums.InspectionResult;
import com.project.mes.workorder.domain.entity.WorkOrder;

import java.time.LocalDateTime;

public record ProductionRecordResponse(
        Long id,
        Long workOrderId,
        String productCode,
        String productName,
        String equipmentCode,
        String equipmentName,
        String serialNumber,
        double voltage,
        double current,
        InspectionResult inspectionResult,
        LocalDateTime producedAt
) {

    public static ProductionRecordResponse from(ProductionRecord record) {
        WorkOrder workOrder = record.getWorkOrder();

        return new ProductionRecordResponse(
                record.getId(),
                workOrder.getId(),
                workOrder.getProduct().getCode(),
                workOrder.getProduct().getName(),
                workOrder.getEquipment().getCode(),
                workOrder.getEquipment().getName(),
                record.getSerialNumber(),
                record.getVoltage(),
                record.getCurrent(),
                record.getInspectionResult(),
                record.getProducedAt()
        );
    }
}
