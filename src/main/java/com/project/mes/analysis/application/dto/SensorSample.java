package com.project.mes.analysis.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.mes.sensor.presentation.response.SensorDataResponse;

import java.time.LocalDateTime;

// 측정 ID는 저장에, 가상 이상 여부는 판정 비교에 사용한다.
public record SensorSample(
        Long sensorDataId,
        double motorCurrent,
        double vibration,
        double airPressure,
        double temperature,
        boolean actualAnomaly,
        // Python 3.9의 ISO 파서가 읽을 수 있도록 DB의 마이크로초 정밀도를 고정 형식으로 전달한다.
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM-dd'T'HH:mm:ss.SSSSSS")
        LocalDateTime measuredAt
) {
    public static SensorSample from(SensorDataResponse response) {
        return new SensorSample(
                response.Id(),
                response.motorCurrent(),
                response.vibration(),
                response.airPressure(),
                response.temperature(),
                response.actualAnomaly(),
                response.measuredAt()
        );
    }
}
