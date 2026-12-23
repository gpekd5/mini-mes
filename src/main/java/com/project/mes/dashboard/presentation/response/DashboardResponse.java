package com.project.mes.dashboard.presentation.response;

import com.project.mes.equipment.presentation.response.EquipmentResponse;

import java.util.List;

public record DashboardResponse(
        ProductionSummaryResponse productionSummaryResponse,
        List<EquipmentResponse> equipments
) {
}
