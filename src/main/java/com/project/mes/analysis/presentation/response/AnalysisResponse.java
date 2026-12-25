package com.project.mes.analysis.presentation.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record AnalysisResponse(
        Long equipmentId,
        int sampleCount,
        double durationSeconds,
        SensorStatistics motorCurrent,
        SensorStatistics vibration,
        SensorStatistics airPressure,
        SensorStatistics temperature,
        List<Anomaly> anomalies,
        Comparison comparison,
        Map<String, SensorCondition> conditions
) {
    public record SensorStatistics(double mean, double standardDeviation, Double trendPerSecond) {
    }

    public record Anomaly(
            Long sensorDataId, LocalDateTime measuredAt, boolean actualAnomaly, boolean ruleAnomaly,
            List<String> ruleSensors, boolean mlAnomaly, double anomalyScore
    ) {
    }

    public record Comparison(ConfusionMatrix rule, ConfusionMatrix ml) {
    }

    public record ConfusionMatrix(int truePositive, int trueNegative, int falsePositive, int falseNegative) {
    }

    public record SensorCondition(Trend trend, Frequency frequency) {
    }

    public record Trend(
            List<DailyMedian> dailyMedians, Double slopePerDay, Double rSquared, String direction,
            String estimatedLimit, LocalDateTime estimatedAt
    ) {
    }

    public record DailyMedian(LocalDate date, double value) {
    }

    public record Frequency(
            List<DailyFrequency> daily, PeriodFrequency recent, PeriodFrequency previous, Double increasePercent
    ) {
    }

    public record DailyFrequency(LocalDate date, int rawEventCount, int eventCount, double observedHours, Double eventsPerHour) {
    }

    public record PeriodFrequency(int rawEventCount, int eventCount, double observedHours, Double eventsPerHour) {
    }
}
