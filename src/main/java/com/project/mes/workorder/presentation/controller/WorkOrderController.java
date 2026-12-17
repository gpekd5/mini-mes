package com.project.mes.workorder.presentation.controller;

import com.project.mes.common.response.ApiResponse;
import com.project.mes.workorder.application.service.WorkOrderService;
import com.project.mes.workorder.presentation.request.WorkOrderRequest;
import com.project.mes.workorder.presentation.request.WorkOrderStatusRequest;
import com.project.mes.workorder.presentation.response.WorkOrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/work-orders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @PostMapping
    public ResponseEntity<ApiResponse<WorkOrderResponse>> createWorkOrder(
            @Valid @RequestBody WorkOrderRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(workOrderService.createWorkOrder(request)));
    }

    @GetMapping
    public ApiResponse<List<WorkOrderResponse>> getWorkOrders() {
        return ApiResponse.success(workOrderService.getWorkOrders());
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrderResponse> getWorkOrder(@PathVariable Long id) {
        return ApiResponse.success(workOrderService.getWorkOrder(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<WorkOrderResponse> updateWorkOrder(
            @PathVariable Long id, @Valid @RequestBody WorkOrderRequest request
    ) {
        return ApiResponse.success(workOrderService.updateWorkOrder(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkOrder(@PathVariable Long id) {

        workOrderService.deleteWorkOrder(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<WorkOrderResponse> changeStatus(
            @PathVariable Long id, @Valid @RequestBody WorkOrderStatusRequest request
    ) {
        return ApiResponse.success(workOrderService.changeStatus(id, request));
    }


}
