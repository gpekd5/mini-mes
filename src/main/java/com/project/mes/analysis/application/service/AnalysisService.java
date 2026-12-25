package com.project.mes.analysis.application.service;

import com.project.mes.analysis.application.dto.SensorSample;
import com.project.mes.analysis.domain.exception.AnalysisErrorCode;
import com.project.mes.analysis.infrastructure.python.PythonAnalysisRunner;
import com.project.mes.analysis.presentation.response.AnalysisResponse;
import com.project.mes.common.exception.CustomException;
import com.project.mes.sensor.application.service.SensorDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final SensorDataService sensorDataService;
    private final PythonAnalysisRunner pythonAnalysisRunner;

    public AnalysisResponse analyze(Long equipmentId) {
        // 조회 서비스의 읽기 트랜잭션이 끝난 뒤 Python 프로세스를 실행한다.
        List<SensorSample> samples = sensorDataService.getSensorData(equipmentId)
                .stream()
                .map(SensorSample::from)
                .toList();

        if (samples.isEmpty()) {
            throw new CustomException(AnalysisErrorCode.NO_SENSOR_DATA);
        }

        return pythonAnalysisRunner.run(equipmentId, samples);
    }
}
