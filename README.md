
```
ai-proejct
├─ .idea
│  ├─ ai-proejct.iml
│  ├─ inspectionProfiles
│  │  └─ profiles_settings.xml
│  ├─ misc.xml
│  ├─ modules.xml
│  ├─ vcs.xml
│  └─ workspace.xml
├─ ai
│  ├─ data
│  │  ├─ features
│  │  │  ├─ Y_-_Exercise
│  │  │  ├─ 굿모닝
│  │  │  ├─ 니푸쉬업
│  │  │  ├─ 라잉_레그_레이즈
│  │  │  ├─ 바이시클_크런치
│  │  │  ├─ 사이드_런지
│  │  │  ├─ 스탠딩_니업
│  │  │  ├─ 스탠딩_사이드_크런치
│  │  │  ├─ 스텝_백워드_다이나믹_런지
│  │  │  ├─ 스텝_포워드_다이나믹_런지
│  │  │  ├─ 시저크로스
│  │  │  ├─ 크런치
│  │  │  ├─ 크로스_런지
│  │  │  ├─ 푸시업
│  │  │  └─ 힙쓰러스트
│  │  ├─ processed
│  │  └─ raw
│  │   
│  ├─ models
│  │  ├─ checkpoints
│  │  └─ saved_models
│  ├─ requirements.txt
│  └─ scripts
│     ├─ build_dataset.py
│     ├─ convert_to_tflite.py
│     ├─ evaluate_model.py
│     ├─ segment_data.py
│     └─ train_model.py
├─ database
│  ├─ migrations
│  └─ schema.sql
├─ docs
│  ├─ Project_Proposal.md
│  └─ System_Design_Document.md
├─ packages
│  └─ common-types
└─ services
   ├─ admin-web
   │  ├─ package-lock.json
   │  ├─ package.json
   │  ├─ public

   │  ├─ README.md
   │  └─ src
   │     ├─ App.css
   │     ├─ App.js
   │     ├─ App.test.js
   │     ├─ components
   │     │  ├─ AdminSidebar.jsx
   │     │  ├─ ExerciseDetailModal.jsx
   │     │  ├─ Header.jsx
   │     │  ├─ InquiryReplyModal.jsx
   │     │  └─ MemberDetailModal.jsx
   │     ├─ index.css
   │     ├─ index.js
   │     ├─ logo.svg
   │     ├─ pages
   │     │  ├─ ActivityLogPage.jsx
   │     │  ├─ AdminDashboard.jsx
   │     │  ├─ AIManagerPage.jsx
   │     │  ├─ DashboardPage.jsx
   │     │  ├─ ExerciseManagementPage.jsx
   │     │  ├─ InquiryManagementPage.jsx
   │     │  ├─ LoginPage.jsx
   │     │  ├─ MemberManagementPage.jsx
   │     │  └─ StatisticsPage.jsx
   │     ├─ reportWebVitals.js
   │     ├─ setupTests.js
   │     └─ styles
   │        └─ GlobalStyles.css
   ├─ backend-api
   │  ├─ admin
   │  │  ├─ controller
   │  │  ├─ dto
   │  │  └─ service
   │  ├─ BackendApplication.java
   │  ├─ build.gradle
   │  ├─ core
   │  │  ├─ config
   │  │  │  ├─ CorsConfig.java
   │  │  │  └─ SecurityConfig.java
   │  │  ├─ entity
   │  │  │  ├─ Admin.java
   │  │  │  ├─ AiModel.java
   │  │  │  ├─ EditLog.java
   │  │  │  ├─ Exercise.java
   │  │  │  ├─ ExerciseRep.java
   │  │  │  ├─ ExerciseSet.java
   │  │  │  ├─ MileageLedger.java
   │  │  │  ├─ Suggestion.java
   │  │  │  ├─ SuggestionReply.java
   │  │  │  ├─ User.java
   │  │  │  └─ UserExercise.java
   │  │  ├─ exception
   │  │  │  ├─ CustomException.java
   │  │  │  └─ GlobalExceptionHandler.java
   │  │  ├─ jwt
   │  │  │  ├─ JwtAuthenticationFilter.java
   │  │  │  └─ JwtUtil.java
   │  │  └─ repository
   │  │     ├─ AdminRepository.java
   │  │     ├─ AiModelRepository.java
   │  │     ├─ EditLogRepository.java
   │  │     ├─ ExerciseRepository.java
   │  │     ├─ ExerciseRepRepository.java
   │  │     ├─ ExerciseSetRepository.java
   │  │     ├─ MileageLedgerRepository.java
   │  │     ├─ SuggestionReplyRepository.java
   │  │     ├─ SuggestionRepository.java
   │  │     ├─ UserExerciseRepository.java
   │  │     └─ UserRepository.java
   │  ├─ src
   │  └─ user
   │     ├─ controller
   │     │  ├─ AuthController.java
   │     │  ├─ ChallengeController.java
   │     │  ├─ ExerciseController.java
   │     │  ├─ InquiryController.java
   │     │  ├─ MileageController.java
   │     │  ├─ RecordController.java
   │     │  ├─ StatController.java
   │     │  └─ UserController.java
   │     ├─ dto
   │     │  ├─ InquiryRequestDto.java
   │     │  ├─ LoginRequestDto.java
   │     │  ├─ RecordRequestDto.java
   │     │  ├─ SignupRequestDto.java
   │     │  └─ UserResponseDto.java
   │     └─ service
   │        ├─ AuthService.java
   │        ├─ ChallengeService.java
   │        ├─ ExerciseService.java
   │        ├─ InquiryService.java
   │        ├─ MileageService.java
   │        ├─ RecordService.java
   │        ├─ StatService.java
   │        └─ UserService.java
   └─ mobile-app
      ├─ .idea
      │  ├─ .name
      │  ├─ AndroidProjectSystem.xml
      │  ├─ compiler.xml
      │  ├─ deploymentTargetSelector.xml
      │  ├─ gradle.xml
      │  ├─ inspectionProfiles
      │  │  └─ Project_Default.xml
      │  ├─ migrations.xml
      │  ├─ misc.xml
      │  ├─ runConfigurations.xml
      │  └─ vcs.xml
      ├─ app
      │  ├─ build.gradle.kts
      │  ├─ proguard-rules.pro
      │  └─ src
      │     ├─ androidTest
      │     │  └─ java
      │     │     └─ com
      │     │        └─ example
      │     │           └─ myapplication2
      │     │              └─ ExampleInstrumentedTest.kt
      │     ├─ main
      │     │  ├─ AndroidManifest.xml
      │     │  ├─ java
      │     │  │  └─ com
      │     │  │     └─ example
      │     │  │        └─ myapplication2
      │     │  │           ├─ MainActivity.kt
      │     │  │           └─ ui
      │     │  │              └─ theme
      │     │  │                 ├─ Color.kt
      │     │  │                 ├─ Theme.kt
      │     │  │                 └─ Type.kt
      │     │  └─ res
      │     │     ├─ drawable
      │     │     │  ├─ ic_launcher_background.xml
      │     │     │  └─ ic_launcher_foreground.xml
      │     │     ├─ mipmap-anydpi-v26
      │     │     │  ├─ ic_launcher.xml
      │     │     │  └─ ic_launcher_round.xml
      │     │     ├─ mipmap-hdpi
      │     │     │  ├─ ic_launcher.webp
      │     │     │  └─ ic_launcher_round.webp
      │     │     ├─ mipmap-mdpi
      │     │     │  ├─ ic_launcher.webp
      │     │     │  └─ ic_launcher_round.webp
      │     │     ├─ mipmap-xhdpi
      │     │     │  ├─ ic_launcher.webp
      │     │     │  └─ ic_launcher_round.webp
      │     │     ├─ mipmap-xxhdpi
      │     │     │  ├─ ic_launcher.webp
      │     │     │  └─ ic_launcher_round.webp
      │     │     ├─ mipmap-xxxhdpi
      │     │     │  ├─ ic_launcher.webp
      │     │     │  └─ ic_launcher_round.webp
      │     │     ├─ values
      │     │     │  ├─ colors.xml
      │     │     │  ├─ strings.xml
      │     │     │  └─ themes.xml
      │     │     └─ xml
      │     │        ├─ backup_rules.xml
      │     │        └─ data_extraction_rules.xml
      │     └─ test
      │        └─ java
      │           └─ com
      │              └─ example
      │                 └─ myapplication2
      │                    └─ ExampleUnitTest.kt
      ├─ build.gradle.kts
      ├─ gradle
      │  ├─ libs.versions.toml
      │  └─ wrapper
      │     ├─ gradle-wrapper.jar
      │     └─ gradle-wrapper.properties
      ├─ gradle.properties
      ├─ gradlew
      ├─ gradlew.bat
      └─ settings.gradle.kts

```