package com.project.mes.dashboard.presentation.response;

import java.time.LocalDate;

public record ProductionSummaryResponse(
        LocalDate date,
        long targetQuantity,
        long producedQuantity,
        long okQuantity,
        long ngQuantity,
        double achievementRate,
        double defectRate
) {

    public static ProductionSummaryResponse of(
            LocalDate date,
            long targetQuantity,
            long okQuantity,
            long ngQuantity
    ) {
        long producedQuantity = okQuantity + ngQuantity;

        return new ProductionSummaryResponse(
                date,
                targetQuantity,
                producedQuantity,
                okQuantity,
                ngQuantity,
                calculateRate(producedQuantity, targetQuantity),
                calculateRate(ngQuantity, producedQuantity)
        );
    }

    // 분모가 0인 경우에도 유효한 비율 값을 반환
    private static double calculateRate(long numerator, long denominator) {

        if (denominator == 0) {
            return 0.0;
        }

        return numerator * 100.0 / denominator;
    }
}
