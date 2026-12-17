package com.project.mes.product.application.service;

import com.project.mes.product.infrastructure.repository.ProductRepository;
import com.project.mes.product.presentation.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service // 비즈니스 로직을 담당하는 Spring Bean으로 등록
@RequiredArgsConstructor // final 필드의 생성자를 자동 생성하여 Repository 의존성 주입
@Transactional(readOnly = true) // 조회 전용 트랜잭션 설정 및 불필요한 변경 감지 최소화
public class ProductService {

    private final ProductRepository productRepository;

    // 전체 제품을 조회하고 Stream을 이용해 Entity 목록을 Response DTO 목록으로 변환
    public List<ProductResponse> getProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }
}
