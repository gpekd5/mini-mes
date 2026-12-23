package com.project.mes.production.infrastructure.repository;

import com.project.mes.production.domain.entity.ProductionRecord;
import com.project.mes.production.domain.enums.InspectionResult;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ProductionRecordRepository extends JpaRepository<ProductionRecord, Long> {

    // 1. 작업 지시별 생산량 조회
    long countByWorkOrder_id(Long workOrderId);

    // 2. 최근 생산 이력 조회
    // 작업 지시, 제품, 설비 정보를 함께 조회하여 N+1 문제 방지
    @EntityGraph(attributePaths = {
            "workOrder",
            "workOrder.product",
            "workOrder.equipment"
    })
    List<ProductionRecord> findAllByOrderByProducedAtDescIdDesc(Pageable pageable);

    // 3. 제품별 최근 생산 이력 조회
    @EntityGraph(attributePaths = {
            "workOrder",
            "workOrder.product",
            "workOrder.equipment"
    })
    List<ProductionRecord> findByWorkOrder_Product_IdOrderByProducedAtDescIdDesc(
            Long productId,
            Pageable pageable
    );

    // 4. 검사 결과별 생산량 집계
    @Query("""
           SELECT p.inspectionResult AS inspectionResult, COUNT (p) AS quantity
           FROM ProductionRecord p
           WHERE p.producedAt >= :startAt
             AND p.producedAt < :endAt
           GROUP BY p.inspectionResult
           """)
    List<InspectionCount> countByInspectionResultForPeriod(
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt
    );

    // JPQL 집계 결과를 필요한 필드만 전달받기 위한 Interface Projection
    interface InspectionCount {
        InspectionResult getInspectionResult();

        long getQuantity();
    }
}


