package com.project.mes.production.infrastructure.repository;

import com.project.mes.production.domain.entity.ProductionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductionRecordRepository extends JpaRepository<ProductionRecord, Long> {

    // 모든 생산량 조회
    long countByWorkOrder_id(Long workOrderId);
}
