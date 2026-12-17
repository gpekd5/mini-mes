package com.project.mes.equipment.presentation.response;

import com.project.mes.equipment.domain.entity.Equipment;

public record EquipmentResponse(
        Long id,
        String code,
        String name
) {

    public static EquipmentResponse from(Equipment equipment) {
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getCode(),
                equipment.getName()
        );
    }
}
