# Mini MES V1 - REST API Specification

## 1. 공통 규칙

- Base URL: /api/v1
- Request / Response: JSON
- 인증 및 인가: 사용하지 않음
- 요청 데이터 유효성 검증 적용
- 공통 응답 및 예외 처리 적용

## 2. 제품 및 설비

| Method | URI | 설명 |
|---|---|---|
| GET | /products | 제품 목록 조회 |
| GET | /equipments | 설비 목록 및 상태 조회 |

## 3. 작업 지시

| Method | URI | 설명 |
|---|---|---|
| POST | /work-orders | 작업 지시 등록 |
| GET | /work-orders | 작업 지시 목록 조회 |
| GET | /work-orders/{id} | 작업 지시 상세 조회 |
| PUT | /work-orders/{id} | 작업 지시 수정 |
| DELETE | /work-orders/{id} | 작업 지시 삭제 |
| PATCH | /work-orders/{id}/status | 생산 시작, 중지, 재개 |

작업 지시 등록 및 수정 요청:

- productId
- equipmentId
- targetQuantity

작업 상태 변경 요청:

- status

작업 지시 수정 및 삭제는 WAITING 상태에서만 허용한다.
COMPLETED 상태는 목표 생산량 도달 시 자동으로 변경한다.

## 4. 생산 및 검사

| Method | URI | 설명 |
|---|---|---|
| GET | /production-records | 최근 생산 및 검사 이력 조회 |

## 5. 센서

| Method | URI | 설명 |
|---|---|---|
| GET | /equipments/{id}/sensors | 설비별 최근 센서 데이터 조회 |

## 6. 대시보드

| Method | URI | 설명 |
|---|---|---|
| GET | /dashboard | 금일 생산, 품질 및 설비 현황 조회 |

## 7. 시뮬레이션

| Method | URI | 설명 |
|---|---|---|
| POST | /simulations/history | 과거 7일 데이터 일괄 생성 |

## 8. 데이터 분석

| Method | URI | 설명 |
|---|---|---|
| POST | /analyses | 본문의 `equipmentId`로 최근 측정 최대 100건 분석 및 저장 |
| GET | /analyses?equipmentId={id} | 설비의 최근 저장 분석 조회 |

POST는 기존 센서 통계와 함께 측정별 판정(`anomalies`), 가상 정답과의 비교(`comparison`), 센서별 추세 및 발생 빈도(`conditions`)를 반환한다. 같은 설비에서 수동·자동 분석이 진행 중이면 409 `ANALYSIS_IN_PROGRESS`, 분석할 데이터가 없으면 404 `NO_SENSOR_DATA`를 반환한다.

GET의 `data`는 `analyzedAt`과 `result`를 포함한다. `result.anomalies`에는 해당 분석의 최신 판정 최대 100건이 포함되고 비교 건수는 해당 분석의 전체 표본을 기준으로 한다. 아직 분석하지 않은 설비의 `data`는 `null`이다.

## 9. AI Assistant

| Method | URI | 설명 |
|---|---|---|
| POST | /ai/chat | 자연어 질의 및 Tool Calling |

요청 항목:

- message

## 10. 보고서

| Method | URI | 설명 |
|---|---|---|
| POST | /reports | 보고서 수동 생성 |
| GET | /reports | 보고서 목록 조회 |
| GET | /reports/{id} | 보고서 상세 조회 |

보고서 생성 요청:

- reportDate
- reportType (NORMAL, AI)

## 11. HTTP 상태 코드

| Code | 설명 |
|---|---|
| 200 | 조회 및 수정 성공 |
| 201 | 데이터 생성 성공 |
| 204 | 삭제 성공 |
| 400 | 잘못된 요청 |
| 404 | 데이터 없음 |
| 409 | 상태 충돌 및 중복 요청 |
| 500 | 서버 내부 오류 |