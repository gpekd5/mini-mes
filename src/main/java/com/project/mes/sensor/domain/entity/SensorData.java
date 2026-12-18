package com.project.mes.sensor.domain.entity;

import com.project.mes.equipment.domain.entity.Equipment;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "sensor_data",
        indexes = {
                @Index(
                        name = "idx_sensor_equipment_time",
                        columnList = "equipment_id, measured_at"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SensorData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(nullable = false)
    private double motorCurrent;

    @Column(nullable = false)
    private double vibration;

    @Column(nullable = false)
    private double airPressure;

    @Column(nullable = false)
    private double temperature;

    @Column(nullable = false)
    private boolean actualAnomaly; // 가상 이상 발생 여부 저장후, 결과 비교용

    @Column(nullable = false)
    private LocalDateTime measuredAt;

    public SensorData(
            Equipment equipment,
            double motorCurrent,
            double vibration,
            double airPressure,
            double temperature,
            boolean actualAnomaly,
            LocalDateTime measuredAt
    ) {
        this.equipment = equipment;
        this.motorCurrent = motorCurrent;
        this.vibration = vibration;
        this.airPressure = airPressure;
        this.temperature = temperature;
        this.actualAnomaly = actualAnomaly;
        this.measuredAt = measuredAt;
    }
}
