package com.project.mes.product.presentation.controller;

import com.project.mes.common.response.ApiResponse;
import com.project.mes.product.application.service.ProductService;
import com.project.mes.product.presentation.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController // REST API 요청을 처리하고 반환 객체를 응답 본문으로 변환
@RequiredArgsConstructor // 생성자 기반으로 Service 의존성 주입
@RequestMapping("/api/v1/products") // 해당 Controller의 공통 API 경로 지정
public class ProductController {

    private final ProductService productService;

    @GetMapping // HTTP GET 요청을 해당 메서드에 매핑
    public ApiResponse<List<ProductResponse>> getProducts() {

        // Service 조회 결과를 공통 응답 형식으로 반환 (기본 HTTP 상태 코드 200)
        return ApiResponse.success(productService.getProducts());
    }
}
