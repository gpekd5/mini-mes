package com.project.mes.analysis.domain.exception;

import com.project.mes.common.exception.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AnalysisErrorCode implements BaseErrorCode {

    NO_SENSOR_DATA(HttpStatus.NOT_FOUND, "분석할 센서 데이터가 없습니다."),
    ANALYSIS_IN_PROGRESS(HttpStatus.CONFLICT, "해당 설비의 분석이 진행 중입니다."),
    PYTHON_EXECUTION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Python 분석 실행에 실패했습니다."),
    PYTHON_EXECUTION_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "Python 분석 실행 시간이 초과되었습니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getCode() {
        return name();
    }
}
