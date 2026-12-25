# Mini MES V1 - ERD

## 1. Entity Relationship Diagram

```mermaid
erDiagram
    product ||--o{ work_order : contains
    equipment ||--o{ work_order : executes
    work_order ||--o{ production_record : produces
    equipment ||--o{ sensor_data : generates
    sensor_data ||--o| anomaly_result : analyzed
    equipment ||--o| analysis_snapshot : latest_analysis

    product {
        BIGINT id PK
        VARCHAR(30) code UK
        VARCHAR(100) name
        DOUBLE voltage_min
        DOUBLE voltage_max
        DOUBLE current_min
        DOUBLE current_max
    }

    equipment {
        BIGINT id PK
        VARCHAR(30) code UK
        VARCHAR(100) name
    }

    work_order {
        BIGINT id PK
        BIGINT product_id FK
        BIGINT equipment_id FK
        INT target_quantity
        VARCHAR(20) status
        DATETIME created_at
        DATETIME updated_at
        DATETIME started_at
        DATETIME completed_at
    }

    production_record {
        BIGINT id PK
        BIGINT work_order_id FK
        VARCHAR(50) serial_number UK
        DOUBLE voltage
        DOUBLE current
        VARCHAR(10) inspection_result
        DATETIME produced_at
    }

    sensor_data {
        BIGINT id PK
        BIGINT equipment_id FK
        DOUBLE motor_current
        DOUBLE vibration
        DOUBLE air_pressure
        DOUBLE temperature
        BOOLEAN actual_anomaly
        DATETIME measured_at
    }

    anomaly_result {
        BIGINT id PK
        BIGINT sensor_data_id FK, UK
        BOOLEAN rule_anomaly
        BOOLEAN ml_anomaly
        DOUBLE anomaly_score
        DATETIME analyzed_at
    }

    analysis_snapshot {
        BIGINT equipment_id PK, FK
        DATETIME analyzed_at
        LONGTEXT result_json
    }

    daily_report {
        BIGINT id PK
        DATE report_date
        VARCHAR(20) report_type
        TEXT content
        DATETIME created_at
    }
```

## 2. 테이블 정의

| 테이블 | 설명 |
|---|---|
| product | 제품 정보 및 검사 허용 기준 |
| equipment | 가상 설비 정보 |
| work_order | 작업 지시 및 생산 상태 |
| production_record | 생산 및 검사 이력 |
| sensor_data | 설비 센서 측정 데이터 |
| anomaly_result | 측정별 규칙 및 ML 판정 결과, 측정 ID 기준 갱신 |
| analysis_snapshot | 설비별 최근 분석의 통계, 비교, 상태 집계 및 조회용 최근 판정 |
| daily_report | 일반 및 AI 일일 보고서 |

## 3. 연관관계

| 관계 | Cardinality |
|---|---|
| Product - WorkOrder | 1:N |
| Equipment - WorkOrder | 1:N |
| WorkOrder - ProductionRecord | 1:N |
| Equipment - SensorData | 1:N |
| SensorData - AnomalyResult | 1:0..1 |

## 4. Enum 정의

| Enum | 값 |
|---|---|
| WorkOrderStatus | WAITING, RUNNING, PAUSED, COMPLETED |
| InspectionResult | OK, NG |
| ReportType | NORMAL, AI |

## 5. 인덱스

| 테이블 | 인덱스 컬럼 |
|---|---|
| work_order | equipment_id, status |
| production_record | work_order_id, produced_at |
| production_record | produced_at |
| sensor_data | equipment_id, measured_at |
| daily_report | report_date, report_type (UNIQUE) |

## 6. 설계 규칙

- 모든 PK는 BIGINT 및 AUTO_INCREMENT를 사용한다.
- Enum은 문자열로 저장한다.
- started_at, completed_at을 제외한 컬럼은 NOT NULL을 적용한다.
- 외래 키가 참조하는 데이터의 삭제를 제한한다.
- 설비 가동 상태는 작업 지시 상태를 기준으로 판단한다.
- 생산 및 검사 데이터는 하나의 테이블로 관리한다.
- 실제 시뮬레이션 이상 여부와 이상 탐지 결과를 분리한다.
- actual_anomaly는 모델 입력값으로 사용하지 않는다.
- 동일한 센서 데이터의 분석 결과는 갱신한다.
- 동일한 날짜와 유형의 보고서는 갱신한다.