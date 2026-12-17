package com.project.mes.workorder.presentation.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WorkOrderRequest(

        @NotNull
        @Positive
        Long productId,

        @NotNull
        @Positive
        Long equipmentId,

        // Integer를 사용하여 입력 누락(null)과 실제 0 입력을 구분하고 유효성을 검증
        @NotNull
        @Positive
        Integer targetQuantity
) {
}
