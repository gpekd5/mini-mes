package com.project.mes.equipment.infrastructure.repository;

import com.project.mes.equipment.domain.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    boolean existsByCode(String code);
}
