package com.project.mes.production.presentation.controller;

import com.project.mes.common.response.ApiResponse;
import com.project.mes.production.application.service.ProductionRecordService;
import com.project.mes.production.presentation.response.ProductionRecordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/production-records")
public class ProductionRecordController {

    private final ProductionRecordService productionRecordService;

    @GetMapping
    public ApiResponse<List<ProductionRecordResponse>> getProductionRecords(
            @RequestParam(required = false) Long productId
    ) {
        return ApiResponse.success(productionRecordService.getProductionRecords(productId));
    }

}
