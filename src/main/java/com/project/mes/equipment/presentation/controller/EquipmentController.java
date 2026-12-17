package com.project.mes.equipment.presentation.controller;

import com.project.mes.common.response.ApiResponse;
import com.project.mes.equipment.application.service.EquipmentService;
import com.project.mes.equipment.presentation.response.EquipmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/equipments")
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping
    public ApiResponse<List<EquipmentResponse>> getEquipments() {
        return ApiResponse.success(equipmentService.getEquipments());
    }
}
