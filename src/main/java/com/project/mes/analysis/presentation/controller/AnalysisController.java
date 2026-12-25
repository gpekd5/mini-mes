package com.project.mes.analysis.presentation.controller;

import com.project.mes.analysis.application.service.AnalysisResultService;
import com.project.mes.analysis.application.service.AnalysisService;
import com.project.mes.analysis.presentation.request.AnalysisRequest;
import com.project.mes.analysis.presentation.response.AnalysisResponse;
import com.project.mes.analysis.presentation.response.RecentAnalysisResponse;
import com.project.mes.common.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/analyses")
public class AnalysisController {

    private final AnalysisService analysisService;
    private final AnalysisResultService analysisResultService;

    @GetMapping
    public ApiResponse<RecentAnalysisResponse> latest(@RequestParam @Positive Long equipmentId) {
        return ApiResponse.success(analysisResultService.latest(equipmentId));
    }

    @PostMapping
    public ApiResponse<AnalysisResponse> analyze(@Valid @RequestBody AnalysisRequest request) {
        return ApiResponse.success(analysisService.analyze(request.equipmentId()));
    }
}
