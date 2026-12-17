package com.project.mes.product.infrastructure.repository;

import com.project.mes.product.domain.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository를 상속하여 기본 CRUD 기능을 제공받음 (Entity 타입, PK 타입)
public interface ProductRepository extends JpaRepository<Product, Long> {

    // 쿼리 메서드를 이용해 제품 코드의 존재 여부 확인 및 초기 데이터 중복 등록 방지
    boolean existsByCode(String code);
}
