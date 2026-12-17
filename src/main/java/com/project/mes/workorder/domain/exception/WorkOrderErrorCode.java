package com.project.mes.workorder.domain.exception;

import com.project.mes.common.exception.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum WorkOrderErrorCode implements BaseErrorCode {

    WORK_ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "작업 지시를 찾을 수 없습니다."),
    INVALID_TARGET_QUANTITY(HttpStatus.BAD_REQUEST, "목표 생산량은 1 이상이어야 합니다."),
    WORK_ORDER_NOT_WAITING(HttpStatus.CONFLICT, "대기 상태의 작업 지시만 수정하거나 삭제할 수 있습니다."),
    INVALID_STATUS_TRANSITION(HttpStatus.CONFLICT, "변경할 수 없는 작업 상태입니다."),
    EQUIPMENT_ALREADY_IN_USE(HttpStatus.CONFLICT, "해당 설비에 진행 중인 작업 지시가 존재합니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getCode() {
        return name();
    }
}
