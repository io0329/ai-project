# PerfectFit: CRNN 기술을 활용한 AI 홈트레이닝 자세 교정 서비스

![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white) ![React](https://img.shields.io/badge/React-61DAFB?style=for-the-badge&logo=react&logoColor=black) ![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white) ![TensorFlow](https://img.shields.io/badge/TensorFlow-FF6F00?style=for-the-badge&logo=tensorflow&logoColor=white) ![Python](https://img.shields.io/badge/Python-3776AB?style=for-the-badge&logo=python&logoColor=white)

## 📖 프로젝트 개요

[cite_start]'헬시 플레저' 트렌드와 함께 홈 트레이닝이 대중화되었지만, 많은 사용자들이 전문 트레이너 없이 부정확한 자세로 운동하여 운동 효과가 감소하거나 부상을 입는 문제에 직면하고 있습니다 [cite: 958-959].

본 프로젝트는 이러한 문제를 해결하기 위해, 스마트폰 카메라와 AI 기술을 활용하여 사용자의 운동 자세를 실시간으로 분석하고 정확한 교정 피드백을 제공하는 **AI 홈트레이닝 코칭 서비스**를 개발하는 것을 목표로 합니다.

---

## ✨ 주요 기능

### 📱 사용자 (모바일 앱)
* [cite_start]**실시간 자세 교정**: ML Kit Pose Detection으로 추출된 관절 좌표를 온디바이스(On-Device) AI 모델이 실시간으로 분석하여, "허리를 펴세요!"와 같은 즉각적인 피드백을 제공합니다 [cite: 1022, 1332-1338].
* [cite_start]**자동 횟수 카운팅**: AI가 운동 동작의 패턴을 인식하여 정확한 반복 횟수를 자동으로 측정하고 기록합니다 [cite: 1023, 1339-1343].
* [cite_start]**경쟁 모드**: 과거 자신의 최고 기록 영상을 보며 함께 운동하며 기록 경신에 도전할 수 있습니다 [cite: 1025, 1344-1351].
* [cite_start]**운동 기록 및 통계**: 일간/주간/월간 운동 기록과 통계를 그래프로 확인하며 성과를 추적할 수 있습니다 [cite: 1030, 1352-1356].
* **챌린지 및 마일리지**: '오늘의 목표' 달성을 통해 마일리지를 획득하고, 새로운 운동 콘텐츠를 해금하는 재미 요소를 제공합니다.

### 🧑‍💻 관리자 (웹)
* [cite_start]**대시보드**: 신규 가입자, 활성 사용자, 운동 실행 수 등 핵심 지표를 한눈에 모니터링합니다 [cite: 1063-1065, 1424-1429].
* [cite_start]**AI 모델 관리**: 훈련된 AI 모델을 버전별로 관리하고, 성능 지표(정확도, F1-Score 등)를 확인하며, 서비스에 배포할 모델을 선택(활성화)하거나 재훈련을 명령할 수 있습니다 [cite: 1066-1068, 1430-1436].
* **사용자 및 운동 관리**: 전체 회원 정보를 관리하고, 새로운 운동 콘텐츠를 등록하거나 수정합니다.
* **통계 및 로그**: 사용자들의 운동 선택률 통계를 분석하고, 관리자들의 주요 활동 로그를 추적하여 시스템을 안정적으로 운영합니다.

---

## ⚙️ 시스템 아키텍처

본 프로젝트는 역할과 책임이 명확하게 분리된 3-Tier 아키텍처를 기반으로 합니다.

1.  **Client (모바일 앱)**: 사용자와의 실시간 상호작용을 담당합니다. [cite_start]**ML Kit**으로 자세를 추정하고, 기기 내부에 탑재된 **`.tflite`** 모델을 통해 **온디바이스 AI 추론**을 수행하여 빠른 피드백을 제공합니다 [cite: 1253-1256].
2.  **Service Server (Spring Boot 백엔드)**: 전체 서비스의 중앙 허브 역할을 합니다. 모든 API 요청을 처리하고, 비즈니스 로직을 수행하며, 데이터베이스를 관리합니다. [cite_start]또한 관리자의 요청에 따라 AI 서버에 모델 훈련을 명령합니다 [cite: 1258-1262].
3.  **AI Server (Python)**: **모델 훈련에만 집중**하는 독립된 서버입니다. [cite_start]백엔드의 명령을 받아 원본 데이터를 전처리하고, TensorFlow/Keras를 사용하여 CNN-GRU 모델을 훈련시킨 뒤, 결과물(`.keras`, `.tflite` 등)을 생성합니다 [cite: 1265-1266].

---

## 🛠️ 기술 스택

| 구분 | 기술 |
| :--- | :--- |
| **Backend** | `Java 17`, `Spring Boot`, `Spring Security`, `JWT`, `JPA` |
| **Frontend (Admin)** | `React`, `JavaScript`, `Styled-components` |
| **Mobile App** | `Android`, `Kotlin`, `ML Kit Pose Detection` |
| **AI** | `Python`, `TensorFlow`, `Keras`, `MediaPipe`, `Scikit-learn` |
| **Database** | `MariaDB` |
| **Tools** | `Git`, `GitHub`, `Gradle`, `IntelliJ`, `VS Code`, `Android Studio` |

---

## 🚀 시작하기 (Getting Started)

### 사전 요구사항
* JDK 17
* Node.js v18 이상
* Python 3.9 이상

### 1. 백엔드 서버 실행 (`backend-api`)
```bash
# 1. 폴더 이동
cd services/backend-api

# 2. application.properties 파일에 DB 연결 정보 설정
# (src/main/resources/application.properties)

# 3. Gradle을 사용하여 서버 실행
./gradlew bootRun

```

### 2. 관리자 웹 서버 실행 (`admin-web`)
```bash
# 1. 폴더 이동
cd services/admin-web

# 2. 의존성 라이브러리 설치
npm install

# 3. 개발 서버 실행
npm start

```
### 3. AI스크립트 (`ai`)
```bash
# 1. 폴더 이동
cd ai

# 2. 의존성 라이브러리 설치
pip install -r requirements.txt

# 3. 로컬 테스트용 훈련 스크립트 실행
python scripts/training/5.train_all_models(local_test).py
```

### 팀원 및 역할

| 역할 | 이름 | 주요 담당 |
| :--- | :--- | :--- |
| **팀장 / AI** | 김선호 | AI 모델 설계, 훈련 파이프라인 구축 및 서버 연동 |
| **백엔드** | 이준우 | Spring Boot 기반 REST API 설계 및 개발 |
| **모바일 앱** | 양준석 | 안드로이드 앱 UI/UX 및 기능 구현 |
| **관리자 웹** | 채동원 | React 기반 관리자 웹 페이지 UI 및 기능 구현 |
| **데이터베이스** | 이상우 | DB 스키마 설계, 구축 및 데이터 관리 |

---

### 디렉터리 구조

```
ai-proejct/
├── ai/         # AI 모델 훈련 및 데이터 처리 관련 파이썬 코드
├── database/   # DB 스키마(schema.sql) 및 마이그레이션 파일
├── docs/       # 프로젝트 제안서, 설계서 등 문서
└── services/   # 실제 서비스 애플리케이션
    ├── backend-api/  # Spring Boot 백엔드 서버
    ├── admin-web/    # React 기반 관리자 웹
    └── mobile-app/   # Android 모바일 앱
```