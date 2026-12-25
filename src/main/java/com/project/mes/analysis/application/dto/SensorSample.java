package com.project.mes.analysis.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.mes.sensor.presentation.response.SensorDataResponse;

import java.time.LocalDateTime;

// Python 분석에 필요한 측정값만 전달한다.
public record SensorSample(
        double motorCurrent,
        double vibration,
        double airPressure,
        double temperature,
        // Python 3.9의 ISO 파서가 읽을 수 있도록 DB의 마이크로초 정밀도를 고정 형식으로 전달한다.
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM-dd'T'HH:mm:ss.SSSSSS")
        LocalDateTime measuredAt
) {
    public static SensorSample from(SensorDataResponse response) {
        return new SensorSample(
                response.motorCurrent(),
                response.vibration(),
                response.airPressure(),
                response.temperature(),
                response.measuredAt()
        );
    }
}
