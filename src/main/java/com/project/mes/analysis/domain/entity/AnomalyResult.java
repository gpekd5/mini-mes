package com.project.mes.analysis.domain.entity;

import com.project.mes.sensor.domain.entity.SensorData;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "anomaly_result")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnomalyResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sensor_data_id", nullable = false, unique = true)
    private SensorData sensorData;

    @Column(nullable = false)
    private boolean ruleAnomaly;

    @Column(nullable = false)
    private boolean mlAnomaly;

    @Column(nullable = false)
    private double anomalyScore;

    @Column(nullable = false)
    private LocalDateTime analyzedAt;
}
