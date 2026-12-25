package com.project.mes.analysis.presentation.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AnalysisRequest(
        @NotNull
        @Positive
        Long equipmentId
) {
}
