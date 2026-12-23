package com.project.mes.workorder.infrastructure.repository;

import com.project.mes.workorder.domain.entity.WorkOrder;
import com.project.mes.workorder.domain.enums.WorkOrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    // 연관 객체의 ID와 IN 조건을 이용해 설비의 진행 중인 작업 존재 여부 확인
    boolean existsByEquipment_IdAndStatusIn(Long equipmentId, Collection<WorkOrderStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE) // 비관적 쓰기 락으로 동일 작업 지시의 동시 변경 방지
    @Query("SELECT w FROM WorkOrder w WHERE w.id = :id") // 테이블이 아닌 Entity와 필드를 대상으로 JPQL 작성
    Optional<WorkOrder> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT w.id FROM WorkOrder w WHERE w.status = :status")
    List<Long> findIdsByStatus(@Param("status") WorkOrderStatus status);

    boolean existsByEquipment_IdAndStartedAt(Long equipmentId, LocalDateTime startedAt);

    // 진행 중인 작업 지시와 해당 설비를 함께 조회
    @EntityGraph(attributePaths = "equipment")
    List<WorkOrder> findByStatusIn(Collection<WorkOrderStatus> statuses);

    // 해당 기간에 시작환 작업 지시의 목표 생산량 합계 조회
    @Query("""
            SELECT COALESCE(SUM(w.targetQuantity), 0)
                           FROM WorkOrder w
                           WHERE w.startedAt >= :startAt
                             AND w.startedAt < :endAt
           """)
    long sumTargetQuantityForPeriod(
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt
    );
}

