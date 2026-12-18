package com.project.mes.workorder.domain.entity;

import com.project.mes.common.exception.CustomException;
import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.product.domain.entity.Product;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import com.project.mes.workorder.domain.exception.WorkOrderErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "work_order",
        indexes = {
                @Index(
                        name = "idx_work_order_equipment_status",
                        columnList = "equipment_id, status"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 여러 작업 지시가 하나의 제품을 참조하며, 필요한 시점에 제품 정보를 조회
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(nullable = false)
    private int targetQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WorkOrderStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private WorkOrder(
            Product product, Equipment equipment, int targetQuantity, LocalDateTime now
    ) {
        validateTargetQuantity(targetQuantity);

        this.product = product;
        this.equipment = equipment;
        this.targetQuantity = targetQuantity;
        this.status = WorkOrderStatus.WAITING;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public static WorkOrder create(
            Product product, Equipment equipment, int targetQuantity, LocalDateTime now
    ) {
        return new WorkOrder(product, equipment, targetQuantity, now);
    }

    public void update(
            Product product, Equipment equipment, int targetQuantity, LocalDateTime now
    ) {
        validateWaiting();
        validateTargetQuantity(targetQuantity);

        this.product = product;
        this.equipment = equipment;
        this.targetQuantity = targetQuantity;
        this.updatedAt = now;
    }

    public void start(LocalDateTime now) {
        validateStatus(WorkOrderStatus.WAITING);

        this.status = WorkOrderStatus.RUNNING;
        this.startedAt = now;
        this.updatedAt = now;
    }

    public void pause(LocalDateTime now) {
        validateStatus(WorkOrderStatus.RUNNING);

        this.status = WorkOrderStatus.PAUSED;
        this.updatedAt = now;
    }

    public void resume(LocalDateTime now) {
        validateStatus(WorkOrderStatus.PAUSED);

        this.status = WorkOrderStatus.RUNNING;
        this.updatedAt = now;
    }

    public void complete(LocalDateTime now) {
        validateStatus(WorkOrderStatus.RUNNING);

        this.status = WorkOrderStatus.COMPLETED;
        this.updatedAt = now;
        this.completedAt = now;
    }

    public void validateDeletable() {
        validateWaiting();
    }

    private void validateWaiting() {
        if (status != WorkOrderStatus.WAITING) {
            throw new CustomException(WorkOrderErrorCode.WORK_ORDER_NOT_WAITING);
        }
    }

    private void validateStatus(WorkOrderStatus expectedStatus) {
        if (status != expectedStatus) {
            throw new CustomException(WorkOrderErrorCode.INVALID_STATUS_TRANSITION);
        }
    }

    private void validateTargetQuantity(int targetQuantity) {
        if (targetQuantity <= 0) {
            throw new CustomException(WorkOrderErrorCode.INVALID_TARGET_QUANTITY);
        }
    }
}
