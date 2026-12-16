# Mini Project - MES GitHub 규칙

## 1. 브랜치

개인 학습 프로젝트의 초기 구현에서는 `main` 중심으로 관리한다. 필요하면 기능 브랜치를 사용한다.

```text
main
└── feature/sensor-data
```

- 브랜치명은 영어 소문자, `/`, `-`를 사용한다.
- `feature/equipment`, `fix/sensor-validation`처럼 작업 목적을 표현한다.
- 초기 프로젝트 설정과 작은 기능은 main에서 직접 커밋할 수 있다.
- develop, Git Flow, 필수 PR 및 Approve 절차는 초기 구현에 강제하지 않는다.

## 2. 커밋 컨벤션

형식: `type: 한국어 제목`

| 타입 | 의미 |
|---|---|
| feat | 기능 추가 |
| fix | 버그 수정 |
| docs | 문서 수정 |
| style | 동작 변경 없는 포맷 수정 |
| refactor | 동작 변경 없는 구조 개선 |
| test | 테스트 추가 및 수정 |
| chore | 기타 설정 및 관리 |
| build | Gradle 의존성 및 빌드 설정 변경 |
| remove | 파일 및 코드 삭제 |
| rename | 파일 및 폴더 이동·이름 변경 |

```text
chore: Spring Boot 프로젝트 초기 설정
feat: 가상 설비 데이터 생성 기능 구현
test: 센서 데이터 정상 범위 검증
```

- 제목은 50자 이내로 간결하게 작성하며 마침표를 붙이지 않는다.
- 관련된 작업 단위로 커밋하고 의미 없는 커밋 메시지는 지양한다.
- 제목만으로 설명하기 어려운 경우에만 본문을 작성한다.

## 3. 저장소 관리

- README에는 프로젝트 목적, 실행 방법, 실제 구현 범위를 기록한다.
- 코드 컨벤션 및 설계 문서는 `docs/`에서 관리한다.
- DB 비밀번호, API Key, 실제 비밀 설정, `.env` 등은 커밋하지 않는다. 필요한 설정 예시는 비밀값 없이 제공한다.
- 빌드 결과물, 캐시, IDE 개인 설정 등 불필요한 파일은 `.gitignore`로 제외한다. Gradle Wrapper는 저장소에 포함한다.
- 커밋 전 변경 내용을 확인하고 관련 없는 변경을 포함하지 않는다.
- 중요한 설계 판단과 실제 검증 결과는 간단히 기록한다.
- Issue 및 PR은 필요할 때 사용한다. AI가 작성하지 않은 검증 결과를 만들거나 사용자의 판단을 대신하지 않는다.

## 출처

- [BobFull GitHub Rules](https://github.com/gpekd5/bobfull-backend/blob/develop/docs/050-engineering/github-rules.md)
- 기존 커밋 타입과 제목 규칙은 유지하고 팀 기반 브랜치, 리뷰 및 AI 작업 절차는 개인 프로젝트에 맞게 간소화했다.
