package com.project.mes.simulation.presentation.controller;

import com.project.mes.common.response.ApiResponse;
import com.project.mes.simulation.application.service.HistorySimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/simulations")
public class HistorySimulationController {

    private final HistorySimulationService historySimulationService;

    @PostMapping("/history")
    public ApiResponse<Void> generateHistory() {

        historySimulationService.generateHistory();

        return ApiResponse.success(null);
    }
}
