# Mini Project - MES 코드 컨벤션

## 1. 기본 원칙

- 기존 BobFull 개인 고도화 프로젝트의 코드 컨벤션을 기반으로 한다.
- Java 일반 스타일은 [NAVER CAMPUS HACKDAY Java 코딩 컨벤션](https://naver.github.io/hackday-conventions-java/)을 참고하며, 충돌 시 이 문서를 우선한다.
- 사용자가 직접 작성하고 이해할 수 있는 짧고 명확한 코드를 우선한다.
- 기능 범위는 최소화하되 객체지향, 책임 분리, 의존성 주입, 데이터 정합성 등 기본 설계 원칙은 유지한다.
- 실제 필요성이 있을 때만 인터페이스, 추상화, 디자인 패턴과 추가 계층을 도입한다.
- 구현하지 않은 기능을 완료로 표현하지 않는다.

## 2. 패키지 구조

기능 중심(Feature-first)으로 구성하며, 기능 내부에서 책임에 따라 계층을 분리한다.

```text
com.project.mes
├── equipment/
│   ├── presentation/
│   │   ├── controller/
│   │   ├── request/
│   │   └── response/
│   ├── application/
│   │   └── service/
│   ├── domain/
│   │   ├── entity/
│   │   └── exception/
│   └── infrastructure/
│       └── repository/
└── common/
```

- 위 구조는 예시이며 기능과 패키지는 구현할 때 생성한다. 빈 패키지를 미리 만들지 않는다.
- Presentation: HTTP 요청·응답 및 입력 검증.
- Application: 유스케이스 실행, 협력 객체 조합, 트랜잭션 관리.
- Domain: 엔티티, 상태, 비즈니스 규칙 및 오류.
- Infrastructure: 데이터 저장, 외부 시스템 연동, 스케줄러 등 기술 구현.
- `common`에는 실제 공유되는 기반 코드만 둔다.
- 기본 Service와 Spring Data Repository만으로 충분하다면 Command, Result, Port, Adapter 등을 추가하지 않는다. 단순 Repository의 별도 래핑도 강제하지 않는다.

## 3. 네이밍

| 대상 | 규칙 | 예시 |
|---|---|---|
| 클래스·인터페이스 | PascalCase | EquipmentService |
| 메서드·변수 | camelCase | generateSensorData, equipmentId |
| 상수·Enum 값 | UPPER_SNAKE_CASE | MAX_TEMPERATURE, RUNNING |
| Java 패키지 | lowercase | equipment |
| DB 테이블·컬럼 | snake_case | sensor_data, equipment_id |
| Entity | 실제 도메인명 | Equipment |
| HTTP 입출력 | Request, Response | EquipmentCreateRequest, EquipmentResponse |
| 유스케이스 입출력 | Command, Result | 필요할 때만 사용 |
| Service | Service | EquipmentService |
| 조회·쓰기 전용 Service | QueryService, CommandService | 책임 분리가 필요할 때만 사용 |
| Repository | Repository | EquipmentRepository |
| 외부 경계·구현 | Port, Adapter | 실제 외부 경계에 한해 사용 |
| 주기 실행 진입점 | Scheduler | SensorDataScheduler |
| 계산·검증·정책 | Calculator, Validator, Policy | 실제 책임에 따라 사용 |

- public 타입과 파일명을 일치시킨다.
- DTO, Entity 등의 불필요한 접미사는 붙이지 않는다.
- 모든 인터페이스를 Port라고 부르지 않는다. 구현체 이름은 실제 책임과 구현 방식을 표현한다. 복잡 조회 Repository의 인터페이스·구현체는 동일 이름에 Impl을 붙이는 기존 규칙을 따른다.

## 4. Java와 Spring

- Spring Bean은 `final` 필드와 생성자 주입을 사용한다. Lombok `@RequiredArgsConstructor`를 활용할 수 있다.
- Controller는 `@RestController`, `@RequestMapping`을 사용하며 HTTP 변환과 Service 호출만 담당한다. 요청 본문은 필요한 경우 `@Valid`로 검증한다.
- Request, Response, Command, Result는 `record`를 기본으로 사용한다. 명확한 이유가 있을 때만 일반 클래스를 사용한다.
- Service에서 트랜잭션 경계를 관리한다. 조회는 필요한 경우 `@Transactional(readOnly = true)`, 쓰기는 필요한 경우 `@Transactional`을 사용한다. 읽기·쓰기가 섞이면 메서드 단위로 구분한다.
- Entity는 `@Entity`, `@Table`, `@Getter`, `@NoArgsConstructor(access = AccessLevel.PROTECTED)`를 기본으로 하고 실제 DB 매핑에 맞게 작성한다.
- Entity의 상태 변경은 의미 있는 도메인 메서드로 표현한다. Entity를 HTTP 응답으로 직접 반환하지 않는다.
- `@Data`, public `@Setter`, `@AllArgsConstructor`, 무분별한 `@Builder` 사용을 지양한다. 생성자나 정적 팩토리를 우선한다.
- 기본 Repository는 `JpaRepository`를 사용하고 불필요한 구현체나 `@Repository`를 추가하지 않는다.
- 외부 입력, 비즈니스 규칙, DB 제약조건의 검증 책임을 구분하며 같은 검증을 기계적으로 중복하지 않는다.
- 공통 응답 및 예외 처리에는 필요에 따라 BobFull의 `ApiResponse`, `BaseErrorCode`, `CustomException`, `GlobalExceptionHandler` 구조를 재사용한다. 도메인별 오류는 해당 기능에 둔다. 기존 코드의 버전 호환성과 필요성을 확인하고 가져온다.
- 로그는 필요한 클래스에 `@Slf4j`를 사용하며 `log.info("event=SENSOR_COLLECTED equipmentId={}", equipmentId)`처럼 매개변수 치환을 사용한다. 비밀번호, API Key 등 비밀정보는 기록하지 않는다.

## 5. Formatting 및 주석

- Java 들여쓰기는 공백 4칸이다.
- 사용하지 않는 import와 wildcard import를 사용하지 않는다. import 그룹은 빈 줄로 구분한다.
- 처리 단계가 바뀔 때 빈 줄 1줄을 사용하고 불필요한 빈 줄은 제거한다. 파일 끝 개행을 유지한다.
- 조건문·반복문은 중괄호를 사용한다. 긴 호출은 인자 단위로 줄바꿈한다.
- 주요 클래스·메서드의 책임은 필요할 때 짧은 한국어 `//` 주석으로 설명한다.
- 구현 내부 주석은 코드가 보여 주는 동작(What)보다 설계 이유(Why), 제약, 트랜잭션 경계 등을 설명한다.
- 이름만으로 명확한 코드에는 주석을 강제하지 않는다. 긴 JavaDoc은 호출자가 알아야 할 계약이나 제약이 있을 때만 사용한다.
- 주석 처리한 dead code, 임시 메모, 반복 설명은 남기지 않는다.

## 6. JavaScript, HTML, CSS, Python

이번 MES 프로젝트에서 추가하는 최소 규칙이다.

- JavaScript: 변수·함수는 camelCase, 상수는 의미에 맞게 명명한다. `const` 우선, 재할당이 필요한 경우 `let`을 사용한다. 들여쓰기는 공백 2칸이다.
- JavaScript: DOM 변경, API 호출, 데이터 변환, 차트 갱신은 필요한 범위에서 함수로 구분한다. 비동기 호출은 `async/await`와 오류 처리를 사용한다.
- HTML/CSS: 들여쓰기는 공백 2칸, CSS 클래스명은 kebab-case를 기본으로 한다. HTML, CSS, JavaScript 파일을 분리한다.
- Python: 함수·변수는 snake_case, 클래스는 PascalCase, 상수는 UPPER_SNAKE_CASE, 들여쓰기는 공백 4칸을 사용한다. 데이터 조회, 전처리, 분석, 결과 전달은 필요에 따라 함수로 분리한다.
- 모든 언어에서 복잡한 문법보다 가독성을 우선한다. 외부 프레임워크나 포맷 검사 도구는 초기 구현에 강제하지 않는다.

## 출처

- [BobFull Code Convention](https://github.com/gpekd5/bobfull-backend/blob/develop/docs/050-engineering/code-convention.md)
- [BobFull Project Structure](https://github.com/gpekd5/bobfull-backend/blob/develop/docs/040-architecture/project-structure.md)
- BobFull 전용 정책, 기존 Issue 번호, 인프라별 상세 규칙은 제외하고 MES에 맞게 간소화했다.
