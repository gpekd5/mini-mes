package com.project.mes.analysis.infrastructure.scheduler;

import com.project.mes.analysis.application.service.AnalysisService;
import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "analysis.scheduling.enabled", matchIfMissing = true)
public class AnalysisScheduler {

    private final EquipmentRepository equipmentRepository;
    private final AnalysisService analysisService;

    @Scheduled(
            initialDelayString = "${analysis.scheduling.interval:PT5M}",
            fixedDelayString = "${analysis.scheduling.interval:PT5M}",
            scheduler = "analysisTaskScheduler"
    )
    public void analyzePending() {
        for (Equipment equipment : equipmentRepository.findAll()) {
            try {
                analysisService.analyzePending(equipment.getId());
            } catch (RuntimeException exception) {
                log.warn("자동 분석 실패 equipmentId={}", equipment.getId(), exception);
            }
        }
    }
}
