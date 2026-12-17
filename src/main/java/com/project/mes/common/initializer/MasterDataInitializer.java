package com.project.mes.common.initializer;

import com.project.mes.equipment.domain.entity.Equipment;
import com.project.mes.equipment.infrastructure.repository.EquipmentRepository;
import com.project.mes.product.domain.entity.Product;
import com.project.mes.product.infrastructure.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component // Spring Bean으로 등록하여 애플리케이션 시작 시 실행할 수 있도록 함
@RequiredArgsConstructor // final 필드의 생성자를 자동 생성하여 의존성 주입
public class MasterDataInitializer implements ApplicationRunner {

    private final ProductRepository productRepository;
    private final EquipmentRepository equipmentRepository;

    @Override // ApplicationRunner의 run() 메서드를 재정의하여 시작 시 초기 데이터 등록
    @Transactional
    public void run(ApplicationArguments args) {
        initializeProducts();
        initializeEquipments();
    }

    private void initializeProducts() {
        if (!productRepository.existsByCode("MODEL-A")) {
            productRepository.save(new Product(
                    "MODEL-A", "Motor Controller A",
                    11.5, 12.5, 1.8, 2.2));
        }

        if (!productRepository.existsByCode("MODEL-B")) {
            productRepository.save(new Product(
                    "MODEL-B", "Motor Controller B",
                    23.5, 25.5, 2.8, 3.2));
        }
    }

    private void initializeEquipments() {

        for (int i = 1; i <=3; i++) {

            //%02d를 이용해 정수를 최소 두 자리로 표현하고 빈자리를 0으로 채움
            String code = String.format("EQ-%02d", i);
            String name = String.format("Equipment %02d", i);

            if (!equipmentRepository.existsByCode(code)) {
                equipmentRepository.save(new Equipment(code, name));
            }
        }
    }
}
