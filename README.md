# Mini Project - MES

> Manufacturing Data & AI Learning Project

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Python](https://img.shields.io/badge/Python-3776AB?style=flat-square&logo=python&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring%20AI-6DB33F?style=flat-square)

## About

기존 제조업 및 장비 소프트웨어 개발 경험을 활용한 미니 MES(Manufacturing Execution System) 프로젝트입니다.

웹 백엔드 개발에서 나아가 데이터 처리와 분석, 머신러닝, 생성형 AI를 하나의 시스템으로 연결해 보고자 시작했습니다.

기능의 규모는 가볍게 유지하되 직접 설계하고 코드를 작성하면서 각 기술의 사용 목적과 동작 원리를 이해하는 데 집중합니다.

## Data Flow

![MES Data Flow](docs/images/data-flow.png)

*초기 구상 단계의 데이터 흐름이며, 세부 구조는 개발 과정에서 결정합니다.*

## Roadmap

- [x] 개발 환경 및 데이터베이스 구성
- [ ] 가상 제조설비 및 데이터 생성
- [ ] 생산·검사·센서 데이터 수집 및 집계
- [ ] 웹 대시보드 및 데이터 시각화
- [ ] Python 기반 데이터 분석
- [ ] 규칙 기반 및 머신러닝 기반 이상 탐지
- [ ] Spring AI, Tool Calling, AI Agent
- [ ] 일일 보고서 자동화

## 이상 분석 실행

`.env.example`을 참고해 `.env`를 설정하고, 기존 로컬 MySQL을 시작합니다. 프로젝트 루트에서 실행합니다.

```bash
python3 -m venv python/.venv
python/.venv/bin/python -m pip install -r python/requirements.txt
python/.venv/bin/python python/demo_data.py
python/.venv/bin/python python/train.py python/data/training.json
./gradlew bootRun
```

설비 모니터링에서 설비를 선택한 뒤 **수동 분석**을 실행할 수 있습니다. Python 3.9.6을 기준으로 검증했으며 학습 데이터, 모델 재생성, 검증 시나리오는 [이상 분석 문서](docs/ANALYSIS.md)에 정리했습니다.

## Development Rules

- [Code Convention](docs/CODE_CONVENTION.md)
- [Test Convention](docs/TEST_CONVENTION.md)
- [GitHub Rules](docs/GITHUB_RULES.md)

실제 제조설비 대신 가상 데이터를 활용하는 학습 프로젝트입니다.
