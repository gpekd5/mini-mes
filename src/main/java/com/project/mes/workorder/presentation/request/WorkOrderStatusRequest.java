package com.project.mes.workorder.presentation.request;

import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import jakarta.validation.constraints.NotNull;

public record WorkOrderStatusRequest(

        @NotNull
        WorkOrderStatus status
) {
}
