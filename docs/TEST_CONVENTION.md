# Mini Project - MES 테스트 컨벤션

## 1. 기본 원칙

- 기능의 핵심 동작과 실제 실패 위험을 검증한다.
- Java 테스트는 기본적으로 JUnit을 사용하며 테스트 메서드명은 한글 설명형으로 작성한다.
- 단어는 `_`로 구분하고 조건과 기대 결과가 드러나도록 한다.
- 본문은 `given → when → then` 순서로 구분한다.
- 하나의 테스트는 하나의 핵심 동작이나 결과를 검증한다.
- 단순 getter나 내부 구현 세부사항을 기계적으로 테스트하지 않는다.

## 2. 작성 예시

다음은 형식을 보여 주기 위한 예시이며 실제 클래스명과 메서드는 구현에 맞춘다.

```java
@Test
void 정상_범위의_온도_데이터가_생성된다() {
    // given
    double min = 20.0;
    double max = 30.0;

    // when
    double temperature = generator.generate(min, max);

    // then
    assertThat(temperature).isBetween(min, max);
}
```

- `given`: 입력과 사전 상태를 준비한다.
- `when`: 검증 대상 동작을 실행한다.
- `then`: 반환값, 상태, 예외 또는 저장 결과를 검증한다.
- `test1`, `successTest`처럼 의미가 불명확한 이름은 사용하지 않는다.

## 3. 우선 검증 대상

- 정상·이상 데이터 생성과 경계값
- 데이터 저장 및 조회, 필수값과 식별자 정합성
- 생산량·불량률 집계 결과
- 규칙 기반 이상 탐지 결과
- 오류 처리와 트랜잭션 동작(필요한 경우)
- Java, Python, 웹 화면 간 실제 데이터 흐름

가상 데이터에 대한 검증 결과를 실제 설비 고장 예측 성능으로 일반화하지 않는다.

## 4. 검증 기록

- 필요한 기능에 대해 단위 테스트, DB 연동 테스트 또는 직접 API 호출로 검증한다.
- 실제 실행 명령과 결과(PASS, FAIL, HOLD, NOT_RUN)를 간단히 기록한다.
- 실행하지 않은 테스트는 PASS로 기록하지 않는다.
- JavaScript, Python은 초기 구현에서 실제 입출력 검증을 우선하고 필요할 때 자동화 테스트를 추가한다.
- 초기 구현에서 복잡한 테스트 인프라나 테스트 커버리지 목표를 강제하지 않는다.

## 출처

- [BobFull Test Convention](https://github.com/gpekd5/bobfull-backend/blob/develop/docs/050-engineering/test-convention.md)
- 테스트 이름과 작성 형식은 유지하고 검증 대상 및 기록 절차는 MES에 맞게 간소화했다.
