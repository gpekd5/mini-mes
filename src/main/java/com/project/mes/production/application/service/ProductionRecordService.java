package com.project.mes.production.application.service;

import com.project.mes.production.domain.entity.ProductionRecord;
import com.project.mes.production.infrastructure.repository.ProductionRecordRepository;
import com.project.mes.production.presentation.response.ProductionRecordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductionRecordService {

    private final ProductionRecordRepository productionRecordRepository;

    private static final int RECENT_RECORD_LIMIT = 100;

    @Transactional(readOnly = true)
    public List<ProductionRecordResponse> getProductionRecords(Long productId) {

        // 첫 번째 페이지에서 최대 100건으로 조회 범위 제한
        Pageable pageable = PageRequest.of(0, RECENT_RECORD_LIMIT);

        List<ProductionRecord> records;

        if (productId == null) {
            records = productionRecordRepository
                    .findAllByOrderByProducedAtDescIdDesc(pageable);
        } else {
            records = productionRecordRepository
                    .findByWorkOrder_Product_IdOrderByProducedAtDescIdDesc(
                            productId, pageable
                    );
        }

        return records.stream()
                .map(ProductionRecordResponse::from)
                .toList();
    }
}
