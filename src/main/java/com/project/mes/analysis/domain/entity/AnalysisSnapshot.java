package com.project.mes.analysis.domain.entity;

import com.project.mes.equipment.domain.entity.Equipment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 설비당 마지막 분석의 집계와 표시용 판정을 한 건으로 보존한다.
@Entity
@Getter
@Table(name = "analysis_snapshot")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnalysisSnapshot {

    @Id
    private Long equipmentId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(nullable = false)
    private LocalDateTime analyzedAt;

    @Column(nullable = false, columnDefinition = "longtext")
    private String resultJson;

    public AnalysisSnapshot(Equipment equipment) {
        this.equipment = equipment;
    }

    public void update(LocalDateTime analyzedAt, String resultJson) {
        this.analyzedAt = analyzedAt;
        this.resultJson = resultJson;
    }
}
