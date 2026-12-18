package com.project.mes.workorder.application.service;

import com.project.mes.common.exception.CommonErrorCode;
import com.project.mes.common.exception.CustomException;
import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import com.project.mes.product.domain.entity.Product;
import com.project.mes.product.infrastructure.repository.ProductRepository;
import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import com.project.mes.workorder.domain.exception.WorkOrderErrorCode;
import com.project.mes.workorder.infrastructure.repository.WorkOrderRepository;
import com.project.mes.workorder.presentation.request.WorkOrderRequest;
import com.project.mes.workorder.presentation.request.WorkOrderStatusRequest;
import com.project.mes.workorder.presentation.response.WorkOrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final ProductRepository productRepository;
    private final EquipmentRepository equipmentRepository;

    private static final List<WorkOrderStatus> ACTIVES_STATUSES = List.of(
            WorkOrderStatus.RUNNING, WorkOrderStatus.PAUSED
    );

    // 등록
    @Transactional
    public WorkOrderResponse createWorkOrder(WorkOrderRequest request) {

        Product product = findProduct(request.productId());
        Equipment equipment = findEquipment(request.equipmentId());

        WorkOrder workOrder = WorkOrder.create(
                product,
                equipment,
                request.targetQuantity(),
                LocalDateTime.now()
        );

        WorkOrder savedWorkOrder = workOrderRepository.save(workOrder);

        return WorkOrderResponse.from(savedWorkOrder);
    }

    // 전체 조회
    @Transactional(readOnly = true)
    public List<WorkOrderResponse> getWorkOrders() {
        return workOrderRepository.findAll()
                .stream()
                .map(WorkOrderResponse::from)
                .toList();
    }

    // 단건 조회
    @Transactional(readOnly = true)
    public WorkOrderResponse getWorkOrder(Long id) {
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new CustomException(WorkOrderErrorCode.WORK_ORDER_NOT_FOUND));

        return WorkOrderResponse.from(workOrder);
    }

    // 수정
    @Transactional
    public WorkOrderResponse updateWorkOrder(Long id, WorkOrderRequest request) {
        WorkOrder workOrder = findWorkOrderForUpdate(id);

        Product product = findProduct(request.productId());
        Equipment equipment = findEquipment(request.equipmentId());

        // 영속 상태의 Entity를 변경하므로 save() 없이 변경 감지로 반영
        workOrder.update(product, equipment, request.targetQuantity(), LocalDateTime.now());

        return WorkOrderResponse.from(workOrder);
    }

    // 삭제
    @Transactional
    public void deleteWorkOrder(Long id) {
        WorkOrder workOrder = findWorkOrderForUpdate(id);

        workOrder.validateDeletable();

        workOrderRepository.delete(workOrder);
    }

    // 상태 변경 시 락 획득 이전에 커밋된 다른 작업의 최신 상태를 조회
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkOrderResponse changeStatus(Long id, WorkOrderStatusRequest request)
    {
        WorkOrder workOrder = findWorkOrderForUpdate(id);
        LocalDateTime now = LocalDateTime.now();

        switch (request.status()) {
            case RUNNING -> {
                if (workOrder.getStatus() == WorkOrderStatus.WAITING) {
                    startWorkOrder(workOrder, now);
                } else {
                    workOrder.resume(now);
                }
            }

            case PAUSED -> workOrder.pause(now);

            case WAITING, COMPLETED -> throw new CustomException(WorkOrderErrorCode.INVALID_STATUS_TRANSITION);
        }

        return WorkOrderResponse.from(workOrder);
    }

    private void startWorkOrder(WorkOrder workOrder, LocalDateTime now) {
        Long equipmentId = workOrder.getEquipment().getId();

        // 설비 행에 비관적 락을 획득한 상태에서 다른 작업의 존재 여부 확인
        equipmentRepository.findByIdForUpdate(equipmentId)
                .orElseThrow(() -> new CustomException(CommonErrorCode.NOT_FOUND));

        boolean inUse = workOrderRepository.existsByEquipment_IdAndStatusIn(equipmentId, ACTIVES_STATUSES);

        if (inUse) {
            throw new CustomException(WorkOrderErrorCode.EQUIPMENT_ALREADY_IN_USE);
        }

        workOrder.start(now);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new CustomException(CommonErrorCode.NOT_FOUND));
    }

    private Equipment findEquipment(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new CustomException(CommonErrorCode.NOT_FOUND));
    }

    private WorkOrder findWorkOrderForUpdate(Long id) {
        return workOrderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new CustomException(WorkOrderErrorCode.WORK_ORDER_NOT_FOUND));
    }
}
