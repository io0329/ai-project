# 🤖 AI 피트니스 코칭 시스템 README

이 문서는 모바일 앱의 핵심 기능인 **ML Kit 포즈 감지** 및 **실시간 운동 1회(Rep) 카운트** 시스템의 아키텍처와 작동 방식을 설명합니다.

핵심 로직은 `app/src/main/java/com/example/myapplication/analysis` 패키지 내에 구현되어 있습니다.

## 1. ⚙️ 핵심 아키텍처 (Architecture)

본 시스템은 카메라의 위치나 각도에 관계없이 안정적인 카운트를 제공하기 위해, 단순 Y축 좌표 추적 방식이 아닌 **특징 공학(Feature Engineering)**에 기반한 **관절 각도 추적 상태 머신(State Machine)**을 사용합니다.

### 시스템 작동 흐름

1.  **화면 (UI):** `ExerciseCameraScreen`이 사용자가 선택한 운동 이름(예: "푸시업")을 `RepCounterFactory`에 전달합니다.
2.  **팩토리 (Factory):** `RepCounterFactory`는 "푸시업"에 맞는 카운터(`FlexionRepCounter`)와 추적할 관절(팔꿈치), 임계 각도(160°/90°)를 설정하여 `CameraAnalyzer`에 주입합니다.
3.  **ML Kit 연동 (The Eyes):**
    * `CameraAnalyzer`가 CameraX로부터 매 프레임 이미지를 받습니다.
    * `PoseDetectorProcessor`가 ML Kit 기본 모델을 실행하여 이미지에서 33개의 `Pose` 좌표를 추출합니다.
4.  **카운팅 (The Brain):**
    * `CameraAnalyzer`가 `Pose` 좌표를 주입받은 `RepCounter` (즉, `FlexionRepCounter`)로 전달합니다.
    * `RepCounter`는 `AngleUtils`를 이용해 "팔꿈치 각도"를 계산합니다.
    * 계산된 각도를 기준으로 **`RepState` (START -> MID -> START)** 상태를 변경하며 1회를 카운트합니다.
5.  **결과 반환:** `CameraAnalyzer`가 최종 결과인 `(Pose, Int)` (뼈대 좌표, 횟수)를 `ExerciseCameraScreen`의 UI 상태 변수로 전달합니다.
6.  **시각화:** `PoseOverlay`가 `Pose` 객체를 받아 뼈대를 그리고, `Text`가 `Int` 값을 화면에 표시합니다.

---

## 2. 📄 핵심 파일 역할 (`analysis` 패키지)

시스템은 크게 **"The Brain" (카운팅 로직)**, **"The Eyes" (ML Kit 연동)**, **"The Bridge" (UI/카메라 연결)** 세 부분으로 나뉩니다.

### 🧠 The Brain: 카운팅 로직

* `RepCounter.kt` (추상 클래스)
    * **역할:** 모든 카운터의 **"템플릿(부모)"**입니다.
    * `RepState` (START, MID) 상태와 `repCount` 변수 등 모든 카운터가 공통으로 가져야 할 기능을 정의합니다.

* `FlexionRepCounter.kt` (구현 클래스)
    * **역할:** **굴곡(굽힘)** 운동 카운터입니다. (예: 푸시업, 스쿼트, 런지)
    * "폄(START) -> 굽힘(MID) -> 폄(START)" 사이클이 감지될 때 `repCount`를 1 올립니다.

* `ExtensionRepCounter.kt` (구현 클래스)
    * **역할:** **신전(폄)** 운동 카운터입니다. (예: 힙 쓰러스트, Y-Exercise)
    * "굽힘(START) -> 폄(MID) -> 굽힘(START)" 사이클이 감지될 때 `repCount`를 1 올립니다.

* `RepCounterFactory.kt` (팩토리)
    * **역할:** **"운동 이름"**을 입력받아, 그에 맞는 카운터(`FlexionCounter` 또는 `ExtensionCounter`)와 추적할 관절, 임계 각도를 설정하여 반환하는 **"공장장"**입니다.

* `AngleUtils.kt` (유틸리티)
    * **역할:** **"계산기"**입니다. 3개의 관절 좌표(`PoseLandmark`)를 받아 그 사이의 각도를 계산해줍니다.

### 👁️ The Eyes: ML Kit 연동

* `VisionProcessorBase.kt` (기본 클래스)
    * **역할:** ML Kit 예제의 **"엔진 룸"**입니다.
    * 카메라 프레임을 받고, ML 작업을 실행하고, 결과를 콜백하는 저수준(low-level) 처리를 담당하는 기본 뼈대입니다. (프로젝트에 없는 유틸리티는 모두 주석 처리됨)

* `PoseDetectorProcessor.kt` (프로세서)
    * **역할:** **"ML Kit 전문가"**입니다.
    * `VisionProcessorBase`를 상속받아, ML Kit의 기본 AI 모델을 사용하여 실제 33개의 `Pose` 좌표를 추출하고, `CameraAnalyzer`로 콜백을 보냅니다.

### 🌉 The Bridge: UI 및 카메라 연결

* `CameraAnalyzer.kt`
    * **역할:** 시스템의 **"중앙 관제실(Bridge)"**입니다.
    * CameraX의 `Analyzer` 인터페이스를 구현합니다.
    * `PoseDetectorProcessor`를 통해 `Pose` 객체를 받고, 이 `Pose`를 `RepCounter`로 보내 `count`를 계산합니다.
    * 최종 결과인 `(Pose, Int)`를 UI(`ExerciseCameraScreen`)로 전달합니다.

* `GraphicOverlay.java`
    * **역할:** **"투명한 캔버스"**입니다. (Java로 작성된 원본 파일)
    * 카메라 미리 보기 위에 겹쳐져, 뼈대를 그릴 수 있는 영역을 제공하고 좌표를 변환합니다.

* `PoseGraphic.kt`
    * **역할:** **"아티스트"**입니다.
    * `Pose` 객체를 받아, `GraphicOverlay` 캔버스 위에 실제 뼈대(선과 점)를 그리는 로직입니다.

* `PoseOverlay.kt`
    * **역할:** **"Compose 래퍼(Wrapper)"**입니다.
    * Java 기반의 `GraphicOverlay`를 `ExerciseCameraScreen` 같은 Compose UI에서 사용할 수 있도록 감싸줍니다.

---

## 3. 📋 운동별 판정 기준 (Tuning Guide)

모든 운동 판정 기준은 **`RepCounterFactory.kt`** 파일에서 관리합니다.

### 1. 굴곡 (Flexion) 카운터

* **기준:** "관절을 **폈다가(START)** -> **굽혔다가(MID)** -> **다시 폈을 때(START)**" 1회 카운트
* **사용 운동:**

| 운동 이름 | 추적 관절 (중심점) | 임계 각도 (START / MID) |
| :--- | :--- | :--- |
| **푸시업, 니푸쉬업** | 팔꿈치 (L_ELBOW) | 160° / 90° |
| **굿모닝** | 엉덩이 (L_HIP) | 170° / 100° |
| **크런치** | 엉덩이 (L_HIP) | 170° / 140° |
| **모든 런지** | 무릎 (L_KNEE) | 160° / 100° |
| **라잉 레그 레이즈** | 엉덩이 (L_HIP) | 170° / 90° |
| **니업, 크런치 (무릎)** | 무릎 (L_KNEE) | 160° / 90° |
| **시저 크로스** | 엉덩이 (L_HIP) | 170° / 130° |

### 2. 신전 (Extension) 카운터

* **기준:** "관절을 **굽혔다가(START)** -> **폈다가(MID)** -> **다시 굽혔을 때(START)**" 1회 카운트
* **사용 운동:**

| 운동 이름 | 추적 관절 (중심점) | 임계 각도 (START / MID) |
| :--- | :--- | :--- |
| **Y - Exercise** | 어깨 (L_SHOULDER) | 30° / 70° |
| **힙 쓰러스트** | 엉덩이 (L_HIP) | 120° / 160° |

---

## 4. 🔧 중요: 튜닝 및 수정 방법

이 시스템은 뼈대만 제공하며, 정확도를 높이기 위해 다음 항목을 **직접 테스트하고 수정(튜닝)**해야 합니다.

1.  **임계 각도(Threshold) 수정 (필수)**
    * `RepCounterFactory.kt`에 있는 모든 각도 값(예: `160.0`, `90.0`)은 **임의의 추정치**입니다.
    * **직접 운동을 테스트**하면서 "푸시업은 90도가 아니라 100도에서 굽힌 것으로 쳐야겠다" 등 **운동별로 가장 인식이 잘 되는 각도를 찾아 수정**해야 합니다.

2.  **양쪽 관절 추적 (고도화)**
    * 현재 로직은 **왼쪽(LEFT)** 관절만 추적합니다. 사용자가 오른쪽을 기준으로 운동하면 카운트가 안 될 수 있습니다.
    * `FlexionRepCounter` 등을 수정하여 **양쪽(Left, Right) 각도의 평균**을 사용하거나, 둘 중 더 신뢰도(`inFrameLikelihood`)가 높은 쪽의 각도를 사용하도록 로직을 고도화할 수 있습니다.

3.  **특수 운동 로직 분리 (고도화)**
    * `시저 크로스`나 `바이시클 크런치`는 양쪽 다리(무릎)의 상태를 교차로 추적해야 합니다.
    * 현재는 `FlexionRepCounter`를 사용하지만, 더 정확한 카운트를 위해 이 운동들만을 위한 별도의 `RepCounter` 클래스(예: `ScissorCrossCounter.kt`)를 만드는 것이 좋습니다.