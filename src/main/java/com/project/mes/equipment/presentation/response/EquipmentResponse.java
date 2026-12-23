package com.project.mes.equipment.presentation.response;

import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.equipment.domain.enums.EquipmentStatus;

public record EquipmentResponse(
        Long id,
        String code,
        String name,
        EquipmentStatus status
) {

    public static EquipmentResponse from(Equipment equipment, EquipmentStatus status) {
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getCode(),
                equipment.getName(),
                status
        );
    }
}
