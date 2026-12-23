package com.project.mes.equipment.application.service;

import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.equipment.domain.enums.EquipmentStatus;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import com.project.mes.equipment.presentation.response.EquipmentResponse;
import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import com.project.mes.workorder.infrastructure.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final WorkOrderRepository workOrderRepository;

    private static final List<WorkOrderStatus> ACTIVE_STATUSES =
            List.of(WorkOrderStatus.RUNNING, WorkOrderStatus.PAUSED);

    public List<EquipmentResponse> getEquipments() {

        List<WorkOrder> activeOrders = workOrderRepository.findByStatusIn(ACTIVE_STATUSES);

        // 설비 ID를 기준으로 가동 상태를 빠르게 조회하기 위한 Map
        Map<Long, EquipmentStatus> statusMap = new HashMap<>();

        for (WorkOrder workOrder : activeOrders) {

            EquipmentStatus equipmentStatus =
                    workOrder.getStatus() == WorkOrderStatus.RUNNING
                            ? EquipmentStatus.RUNNING : EquipmentStatus.PAUSED;

            statusMap.put(workOrder.getEquipment().getId(), equipmentStatus);
        }

        return equipmentRepository.findAll(Sort.by("id"))
                .stream()
                .map(equipment -> EquipmentResponse.from(
                        equipment,
                        statusMap.getOrDefault(
                                equipment.getId(),
                                EquipmentStatus.IDLE
                        )
                ))
                .toList();
    }
}
