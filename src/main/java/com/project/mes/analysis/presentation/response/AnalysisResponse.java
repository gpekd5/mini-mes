package com.project.mes.analysis.presentation.response;

public record AnalysisResponse(
        Long equipmentId,
        int sampleCount,
        double durationSeconds,
        SensorStatistics motorCurrent,
        SensorStatistics vibration,
        SensorStatistics airPressure,
        SensorStatistics temperature
) {
    public record SensorStatistics(
            double mean,
            double standardDeviation,
            // 측정 시간 차이가 0이면 초당 변화량을 계산할 수 없어 null을 반환한다.
            Double trendPerSecond
    ) {
    }
}
