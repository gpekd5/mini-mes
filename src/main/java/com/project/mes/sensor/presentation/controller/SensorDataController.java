package com.project.mes.sensor.presentation.controller;

import com.project.mes.common.response.ApiResponse;
import com.project.mes.sensor.application.service.SensorDataService;
import com.project.mes.sensor.presentation.response.SensorDataResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/equipments/{id}/sensors")
public class SensorDataController {

    private final SensorDataService sensorDataService;

    @GetMapping
    public ApiResponse<List<SensorDataResponse>> getSensorData(@PathVariable("id") Long equipmentId) {
        return ApiResponse.success(sensorDataService.getSensorData(equipmentId));
    }
}
