package com.project.mes.sensor.presentation.response;

import com.project.mes.sensor.domain.entity.SensorData;

import java.time.LocalDateTime;

public record SensorDataResponse(
        Long Id,
        Long equipmentId,
        double motorCurrent,
        double vibration,
        double airPressure,
        double temperature,
        boolean actualAnomaly,
        LocalDateTime measuredAt
) {
    public static SensorDataResponse from (SensorData sensorData) {
        return new SensorDataResponse(
                sensorData.getId(),
                sensorData.getEquipment().getId(),
                sensorData.getMotorCurrent(),
                sensorData.getVibration(),
                sensorData.getAirPressure(),
                sensorData.getTemperature(),
                sensorData.isActualAnomaly(),
                sensorData.getMeasuredAt()
        );
    }
}
