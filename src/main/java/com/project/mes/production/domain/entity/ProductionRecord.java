package com.project.mes.production.domain.entity;

import com.project.mes.product.domain.entity.Product;
import com.project.mes.production.domain.enums.InspectionResult;
import com.project.mes.workorder.domain.entity.WorkOrder;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "production_record",
        indexes = {
                @Index(
                        name = "idx_production_work_order_time",
                        columnList = "work_order_id, produced_at"
                ),
                @Index(
                        name = "idx_production_time",
                        columnList = "produced_at"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_order_id", nullable = false)
    private WorkOrder workOrder;

    @Column(nullable = false, unique = true, length = 50)
    private String serialNumber;

    @Column(nullable = false)
    private double voltage;

    @Column(nullable = false)
    private double current;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private InspectionResult inspectionResult;

    @Column(nullable = false)
    private LocalDateTime producedAt;

    private ProductionRecord(
            WorkOrder workOrder,
            double voltage,
            double current,
            LocalDateTime now
    ) {
        this.workOrder = workOrder;
        this.serialNumber = UUID.randomUUID().toString(); // 가상 환경이므로 UUID 사용
        this.voltage = voltage;
        this.current = current;
        this.inspectionResult = inspect(workOrder.getProduct(), voltage, current);
        this.producedAt = now;
    }

    public static ProductionRecord create(
            WorkOrder workOrder,
            double voltage,
            double current,
            LocalDateTime now
    ) {
        return new ProductionRecord(workOrder, voltage, current, now);
    }

    // 제품별 검사 허용 범위를 기준으로 양품 및 불량 판정
    private static InspectionResult inspect(
            Product product,
            double voltage,
            double current
    ) {
        boolean voltageOk = voltage >= product.getVoltageMin() && voltage <= product.getVoltageMax();

        boolean currentOk = current >= product.getCurrentMin() && current <= product.getCurrentMax();

        return voltageOk && currentOk ? InspectionResult.OK : InspectionResult.NG;
    }

}
