package com.project.mes.workorder.presentation.response;

import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;

import java.time.LocalDateTime;

public record WorkOrderResponse(
        Long id,
        Long productId,
        String productCode,
        String productName,
        Long equipmentId,
        String equipmentCode,
        String equipmentName,
        int targetQuantity,
        WorkOrderStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime startedAt,
        LocalDateTime completedAt
) {

    public static WorkOrderResponse from(WorkOrder workOrder) {
        return new WorkOrderResponse(
                workOrder.getId(),
                workOrder.getProduct().getId(),
                workOrder.getProduct().getCode(),
                workOrder.getProduct().getName(),
                workOrder.getEquipment().getId(),
                workOrder.getEquipment().getCode(),
                workOrder.getEquipment().getName(),
                workOrder.getTargetQuantity(),
                workOrder.getStatus(),
                workOrder.getCreatedAt(),
                workOrder.getUpdatedAt(),
                workOrder.getStartedAt(),
                workOrder.getCompletedAt()
        );
    }
}
