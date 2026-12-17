package com.project.mes.product.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity // JPA가 관리하는 엔티티로 지정
@Table(name = "product") // 매핑할 DB 테이블 이름 지정
@Getter // 각 필드의 Getter 자동 생성
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA용 기본 생성자 생성 및 외부 호출 제한
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB의 AUTO_INCREMENT를 이용해 ID 자동 생성
    private Long id;

    @Column(nullable = false, unique = true, length = 30) // NOT NULL, UNIQUE, VARCHAR(30) 지정
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private double voltageMin;

    @Column(nullable = false)
    private double voltageMax;

    @Column(nullable = false)
    private double currentMin;

    @Column(nullable = false)
    private double currentMax;

    // @AllArgsConstructor 사용 시 자동 생성되는 ID까지 포함되므로 생성자를 직접 작성
    public Product(String code, String name, double voltageMin, double voltageMax, double currentMin, double currentMax) {
        this.code = code;
        this.name = name;
        this.voltageMin = voltageMin;
        this.voltageMax = voltageMax;
        this.currentMin = currentMin;
        this.currentMax = currentMax;
    }
}
