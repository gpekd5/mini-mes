package com.project.mes.workorder.domain.entity;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.project.mes.common.exception.CustomException;
import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.product.domain.entity.Product;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkOrderTest {

    private final LocalDateTime now =
            LocalDateTime.of(2026, 12, 18, 9, 0);

    @Test
    void 작업_지시를_생성하면_대기_상태이다() {
        // given
        WorkOrder workOrder = createWorkOrder();

        // when & then
        assertEquals(
                WorkOrderStatus.WAITING,
                workOrder.getStatus()
        );
    }

    @Test
    void 생산을_시작하고_중지한_후_재개할_수_있다() {
        // given
        WorkOrder workOrder = createWorkOrder();

        // when
        workOrder.start(now);
        workOrder.pause(now.plusMinutes(1));
        workOrder.resume(now.plusMinutes(2));

        // then
        assertEquals(
                WorkOrderStatus.RUNNING,
                workOrder.getStatus()
        );

        assertEquals(now, workOrder.getStartedAt());
    }

    @Test
    void 대기_상태에서는_생산을_중지할_수_없다() {
        // given
        WorkOrder workOrder = createWorkOrder();

        // when & then
        assertThrows(
                CustomException.class,
                () -> workOrder.pause(now)
        );
    }

    @Test
    void 생산을_시작한_작업은_삭제할_수_없다() {
        // given
        WorkOrder workOrder = createWorkOrder();
        workOrder.start(now);

        // when & then
        assertThrows(
                CustomException.class,
                workOrder::validateDeletable
        );
    }

    private WorkOrder createWorkOrder() {
        Product product = new Product(
                "MODEL-A", "Motor Controller A",
                11.5, 12.5, 1.8, 2.2
        );

        Equipment equipment = new Equipment(
                "EQ-01", "Equipment 01"
        );

        return WorkOrder.create(
                product, equipment, 100, now
        );
    }
}