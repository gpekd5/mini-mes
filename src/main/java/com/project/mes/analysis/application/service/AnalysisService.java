package com.project.mes.analysis.application.service;

import com.project.mes.analysis.application.dto.SensorSample;
import com.project.mes.analysis.domain.exception.AnalysisErrorCode;
import com.project.mes.analysis.infrastructure.python.PythonAnalysisRunner;
import com.project.mes.analysis.presentation.response.AnalysisResponse;
import com.project.mes.common.exception.CustomException;
import com.project.mes.sensor.application.service.SensorDataService;
import com.project.mes.sensor.presentation.response.SensorDataResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisService {

    private static final int AUTO_BATCH_SIZE = 1000;
    private static final int HISTORY_DAYS = 14;

    private final SensorDataService sensorDataService;
    private final PythonAnalysisRunner pythonAnalysisRunner;
    private final AnalysisResultService analysisResultService;
    private final Set<Long> runningEquipment = ConcurrentHashMap.newKeySet();

    public AnalysisResponse analyze(Long equipmentId) {
        if (!runningEquipment.add(equipmentId)) {
            throw new CustomException(AnalysisErrorCode.ANALYSIS_IN_PROGRESS);
        }

        try {
            List<SensorSample> samples = toSamples(sensorDataService.getSensorData(equipmentId));
            if (samples.isEmpty()) {
                throw new CustomException(AnalysisErrorCode.NO_SENSOR_DATA);
            }

            LocalDateTime asOf = LocalDateTime.now();
            return runAndSave(equipmentId, samples, loadHistory(equipmentId, asOf), asOf);
        } finally {
            runningEquipment.remove(equipmentId);
        }
    }

    public void analyzePending(Long equipmentId) {
        if (!runningEquipment.add(equipmentId)) {
            return;
        }

        try {
            LocalDateTime asOf = LocalDateTime.now();
            List<SensorSample> history = null;
            while (true) {
                List<SensorSample> samples = toSamples(
                        sensorDataService.getPendingAnalysisData(equipmentId, asOf, AUTO_BATCH_SIZE)
                );
                if (samples.isEmpty()) {
                    return;
                }
                if (history == null) {
                    history = loadHistory(equipmentId, asOf);
                }
                runAndSave(equipmentId, samples, history, asOf);
            }
        } finally {
            runningEquipment.remove(equipmentId);
        }
    }

    private AnalysisResponse runAndSave(
            Long equipmentId, List<SensorSample> samples, List<SensorSample> history, LocalDateTime asOf
    ) {
        // 조회 트랜잭션이 종료된 상태에서 Python을 실행하고, 성공한 결과만 별도 트랜잭션으로 저장한다.
        AnalysisResponse response = pythonAnalysisRunner.run(equipmentId, samples, history, asOf);
        Set<Long> pendingIds = new HashSet<>(samples.stream().map(SensorSample::sensorDataId).toList());
        if (!equipmentId.equals(response.equipmentId()) || response.sampleCount() != samples.size()
                || response.anomalies() == null
                || !response.anomalies().stream().allMatch(anomaly -> pendingIds.remove(anomaly.sensorDataId()))
                || !pendingIds.isEmpty()) {
            log.error("Python 분석 결과의 측정 ID가 입력과 일치하지 않습니다. equipmentId={}", equipmentId);
            throw new CustomException(AnalysisErrorCode.PYTHON_EXECUTION_FAILED);
        }

        analysisResultService.save(response);
        return response;
    }

    private List<SensorSample> loadHistory(Long equipmentId, LocalDateTime asOf) {
        LocalDateTime from = asOf.toLocalDate().minusDays(HISTORY_DAYS - 1).atStartOfDay();
        return toSamples(sensorDataService.getSensorData(equipmentId, from, asOf));
    }

    private List<SensorSample> toSamples(List<SensorDataResponse> responses) {
        return responses.stream().map(SensorSample::from).toList();
    }
}
