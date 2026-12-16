# Mini MES V1 - System Design

## 1. 시스템 아키텍처

```mermaid
flowchart TD
    Browser["Web Browser<br/>HTML / CSS / JavaScript / Chart.js"]

    subgraph Spring["Spring Boot"]
        Dashboard[Dashboard]
        WorkOrder[Work Order]
        Simulation[Simulation]
        Analysis[Analysis]
        AI[Spring AI]
        Report[Report]
        Scheduler[Scheduler]
    end

    DB[(MySQL)]
    Python["Python<br/>Statistics / Machine Learning"]
    LLM[LLM API]

    Browser <-->|REST API / JSON| Spring
    Spring <-->|Spring Data JPA| DB
    Analysis <-->|ProcessBuilder / JSON| Python
    AI <-->|HTTPS| LLM

    Scheduler --> Simulation
    Scheduler --> Analysis
    Scheduler --> Report

    WorkOrder --> Simulation
    Simulation --> DB
    AI --> Dashboard
    AI --> Analysis
    AI --> Report
```

## 2. 설계 원칙

- 단일 Spring Boot 애플리케이션으로 구성한다.
- 프론트엔드는 Spring Boot static 리소스를 활용한다.
- 기능 중심 패키지 구조를 사용한다.
- Java에서 데이터 생성, 저장, 집계 및 시스템 제어를 담당한다.
- Python에서 통계 분석 및 머신러닝을 담당한다.
- Spring AI에서 LLM 연동 및 Tool Calling을 담당한다.
- 불필요한 메시지 브로커 및 외부 인프라는 도입하지 않는다.

## 3. 패키지 구조

```text
com.project.mes
├── MiniMesApplication.java
├── common/
├── product/
├── equipment/
├── workorder/
├── production/
├── sensor/
├── simulation/
├── dashboard/
├── analysis/
├── ai/
└── report/
```

각 기능 내부는 필요한 계층만 생성한다.

```text
workorder/
├── presentation/
│   ├── controller/
│   ├── request/
│   └── response/
├── application/
│   └── service/
├── domain/
│   ├── entity/
│   └── exception/
└── infrastructure/
    └── repository/
```

세부 코드 작성 규칙은 CODE_CONVENTION.md를 따른다.

## 4. 프로젝트 디렉터리 구조

```text
mini-mes/
├── docs/
├── python/
│   ├── requirements.txt
│   ├── train.py
│   ├── analyze.py
│   └── models/
├── src/
│   ├── main/
│   │   ├── java/com/project/mes/
│   │   └── resources/
│   │       ├── application.yaml
│   │       └── static/
│   │           ├── index.html
│   │           ├── css/
│   │           └── js/
│   └── test/
├── compose.yaml
├── build.gradle
├── .env.example
├── .gitignore
└── README.md
```

## 5. 데이터 생성

### 실시간 데이터

- 작업 지시가 RUNNING 상태인 설비에서 생성한다.
- 생산 및 검사 데이터는 5초마다 생성한다.
- 센서 데이터는 1초마다 생성한다.
- 목표 생산량에 도달하면 작업을 자동 완료한다.
- 일시 중지 또는 완료 시 데이터 생성을 중단한다.

### 과거 데이터

- 최근 7일의 데이터를 일괄 생성한다.
- 설비별 일일 가동 시간은 30분으로 설정한다.
- 생산 데이터는 5초 간격으로 생성한다.
- 센서 데이터는 10초 간격으로 생성한다.
- 실시간 생성과 동일한 데이터 생성 로직을 활용한다.
- 동일 기간의 중복 생성을 방지한다.

## 6. Python 연동

Java ProcessBuilder를 이용하여 Python 프로그램을 실행한다.

1. Java에서 분석 대상 데이터를 조회한다.
2. JSON 형식으로 Python에 전달한다.
3. Python에서 전처리 및 데이터 분석을 수행한다.
4. 분석 결과를 JSON 형식으로 반환한다.
5. Java에서 결과를 저장한다.

모델 학습과 추론은 별도로 수행한다.

- train.py: 머신러닝 모델 학습 및 저장
- analyze.py: 통계 분석 및 이상 탐지
- models/: 학습된 모델 저장

실제 이상 여부는 모델 입력값에서 제외한다.
시계열 분석 시 데이터 측정 간격 차이를 고려한다.

## 7. Spring AI

Spring AI를 이용하여 LLM과 연동한다.

Tool 구성:

- getProductionSummary
- getEquipmentStatus
- runAnalysis
- generateReport

AI는 조회, 분석 및 보고서 생성만 수행할 수 있다.

생산 제어 및 원본 데이터 수정 권한은 제공하지 않는다.

## 8. 스케줄링

Spring Scheduler를 활용한다.

| 작업 | 실행 주기 |
|---|---|
| 생산 데이터 생성 | 5초 |
| 센서 데이터 생성 | 1초 |
| 자동 이상 탐지 | 5분 |
| 일일 보고서 생성 | 매일 07:50 (Asia/Seoul) |

동일한 분석 작업의 중복 실행을 방지한다.

## 9. 보고서 생성

일반 보고서와 AI 보고서는 동일한 집계 데이터를 사용한다.

- 일반 보고서: Java 텍스트 템플릿
- AI 보고서: Spring AI 기반 자연어 생성

생성된 보고서는 MySQL에 저장한다.
자동 보고서는 전날 데이터를 대상으로 한다.