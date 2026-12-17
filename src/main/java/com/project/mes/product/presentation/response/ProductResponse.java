package com.project.mes.product.presentation.response;

import com.project.mes.product.domain.entity.Product;

// record를 이용해 불변 응답 객체를 정의하고 생성자 및 접근 메서드를 자동 생성
public record ProductResponse (
        Long id,
        String code,
        String name,
        double voltageMin,
        double voltageMax,
        double currentMin,
        double currentMax
){
    // 정적 팩토리 메서드를 이용해 Entity를 Response DTO로 변환
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getCode(),
                product.getName(),
                product.getVoltageMin(),
                product.getVoltageMax(),
                product.getCurrentMin(),
                product.getCurrentMax()
        );
    }
}
