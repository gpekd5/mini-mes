package com.project.mes.analysis.infrastructure.python;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.mes.analysis.application.dto.SensorSample;
import com.project.mes.analysis.domain.exception.AnalysisErrorCode;
import com.project.mes.analysis.presentation.response.AnalysisResponse;
import com.project.mes.common.exception.CustomException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class PythonAnalysisRunner {

    private static final long TIMEOUT_SECONDS = 10;

    private final JsonMapper jsonMapper;
    private final String executable;
    private final String scriptPath;

    public PythonAnalysisRunner(
            JsonMapper jsonMapper,
            @Value("${analysis.python.executable}") String executable,
            @Value("${analysis.python.script-path}") String scriptPath
    ) {
        this.jsonMapper = jsonMapper;
        this.executable = executable;
        this.scriptPath = scriptPath;
    }

    public AnalysisResponse run(
            Long equipmentId, List<SensorSample> samples, List<SensorSample> historySamples, LocalDateTime asOf
    ) {
        Path input = null;
        Path output = null;
        Process process = null;

        try {
            input = Files.createTempFile("mini-mes-analysis-input-", ".json");
            output = Files.createTempFile("mini-mes-analysis-output-", ".json");
            jsonMapper.writeValue(input.toFile(), new PythonInput(equipmentId, samples, historySamples, asOf));

            // 표준 입출력을 파일에 연결해 파이프가 가득 차도 종료 대기가 막히지 않도록 한다.
            process = new ProcessBuilder(executable, scriptPath)
                    .redirectInput(input.toFile())
                    .redirectOutput(output.toFile())
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start();

            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                log.warn("Python 분석 실행 시간 초과 equipmentId={}", equipmentId);
                throw new CustomException(AnalysisErrorCode.PYTHON_EXECUTION_TIMEOUT);
            }
            if (process.exitValue() != 0) {
                log.error("Python 분석 비정상 종료 equipmentId={} exitCode={}", equipmentId, process.exitValue());
                throw new CustomException(AnalysisErrorCode.PYTHON_EXECUTION_FAILED);
            }

            AnalysisResponse response = jsonMapper.readerFor(AnalysisResponse.class)
                    .with(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                    .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readValue(output.toFile());

            if (response == null) {
                log.error("Python 분석 결과가 비어 있습니다. equipmentId={}", equipmentId);
                throw new CustomException(AnalysisErrorCode.PYTHON_EXECUTION_FAILED);
            }
            return response;

        } catch (InterruptedException exception) {

            // 호출 스레드의 인터럽트 상태를 복원해 상위 호출자가 취소를 감지할 수 있게 한다.
            Thread.currentThread().interrupt();
            log.warn("Python 분석 실행 중단 equipmentId={}", equipmentId);
            throw new CustomException(AnalysisErrorCode.PYTHON_EXECUTION_FAILED);

        } catch (IOException | JacksonException exception) {

            log.error("Python 분석 입출력 실패 equipmentId={}", equipmentId, exception);
            throw new CustomException(AnalysisErrorCode.PYTHON_EXECUTION_FAILED);

        } finally {

            // 타임아웃이나 인터럽트가 발생해도 파일을 지우기 전에 프로세스 종료를 확인한다.
            if (process != null && process.isAlive()) {
                process.destroyForcibly().onExit().join();
            }
            deleteTempFile(input);
            deleteTempFile(output);
        }
    }

    private void deleteTempFile(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException exception) {
            log.warn("Python 분석 임시 파일 삭제 실패 path={}", path, exception);
        }
    }

    private record PythonInput(
            Long equipmentId,
            List<SensorSample> samples,
            List<SensorSample> historySamples,
            @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM-dd'T'HH:mm:ss.SSSSSS")
            LocalDateTime asOf
    ) {
    }
}
