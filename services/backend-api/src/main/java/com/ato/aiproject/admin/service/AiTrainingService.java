package com.ato.aiproject.admin.service;

import com.ato.aiproject.core.entity.AiModel;
import com.ato.aiproject.core.repository.AiModelRepository;
import com.ato.aiproject.core.entity.Exercise; // Exercise 임포트
import com.ato.aiproject.core.repository.ExerciseRepository; // ExerciseRepository 임포트
import com.ato.aiproject.admin.dto.TrainingJobStatus; // TrainingJobStatus DTO 임포트
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader; // BufferedReader 임포트
import java.io.File;
import java.io.InputStreamReader; // InputStreamReader 임포트
import java.io.IOException;
import java.nio.charset.StandardCharsets; // StandardCharsets 임포트
import java.nio.file.Files;
import java.time.LocalDateTime; // LocalDateTime 임포트
import java.util.Collection; // Collection 임포트
import java.util.Comparator; // Comparator 임포트
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap; // ConcurrentHashMap 임포트
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors; // Collectors 임포트

@Service
public class AiTrainingService {

    private static final Logger log = LoggerFactory.getLogger(AiTrainingService.class);

    @Autowired
    private AiModelRepository aiModelRepository;

    @Autowired
    private ExerciseRepository exerciseRepository; // ExerciseRepository 주입

    @Value("${ai.project.root}")
    private String aiProjectRoot;
    @Value("${ai.script.python-command}")
    private String pythonCommand;
    @Value("${ai.script.train-path}")
    private String trainScriptPath;

    // 학습 작업 상태 저장을 위한 Map
    private final Map<String, TrainingJobStatus> trainingJobs = new ConcurrentHashMap<>();

    /**
     * [로직 수정]
     * AI 모델 학습 작업을 비동기로 실행합니다.
     * exerciseId를 받아 이름을 조회한 후, Python 스크립트에는 exerciseName을 전달합니다.
     */
    @Async
    public void runTrainingTask(Long exerciseId, String version, String jobId) {

        Exercise exercise; // Exercise 객체를 먼저 선언
        String exerciseName; // Python 스크립트에 전달할 이름

        try {
            // [수정] 훈련 시작 전, ID로 Exercise 정보를 먼저 조회합니다.
            exercise = exerciseRepository.findById(exerciseId)
                    .orElseThrow(() -> new NoSuchElementException("DB에 ID가 " + exerciseId + "인 운동('exercises' 테이블)이 존재하지 않습니다."));

            exerciseName = exercise.getName(); // "squat" 같은 이름을 가져옵니다.

        } catch (Exception e) {
            log.error("AI 훈련 작업 시작 실패: Job: {}. 원인: {}", jobId, e.getMessage());
            // [수정] ID로 조회 실패 시 Job 상태를 FAILED로 기록
            TrainingJobStatus earlyJobStatus = new TrainingJobStatus(jobId, "ID: " + exerciseId, version);
            earlyJobStatus.setStatus("FAILED");
            earlyJobStatus.setCompletedAt(LocalDateTime.now());
            earlyJobStatus.setErrorMessage("Java error (pre-script): " + e.getMessage());
            trainingJobs.put(jobId, earlyJobStatus);
            return; // 작업 종료
        }

        // --- [ 작업 상태 초기화 ] ---
        // [수정] 조회한 exerciseName을 사용합니다.
        TrainingJobStatus jobStatus = new TrainingJobStatus(jobId, exerciseName, version);
        trainingJobs.put(jobId, jobStatus);
        // --- [ 초기화 끝 ] ---

        try {
            // --- [ 상태: RUNNING ] ---
            jobStatus.setStatus("RUNNING");
            trainingJobs.put(jobId, jobStatus);

            String scriptFullPath = trainScriptPath;
            log.info("AI 훈련 시작: Command=[{}], Script=[{}], JobID=[{}]", pythonCommand, scriptFullPath, jobId);

            // [수정] executeScript에는 'exerciseName'을 전달합니다. (Python은 npy를 찾아야 하므로)
            String resultJson = executeScript(60, pythonCommand, scriptFullPath, exerciseName, jobId);
            log.debug("AI 스크립트 결과 (JSON): {}", resultJson);

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> result = objectMapper.readValue(resultJson, Map.class);

            if ("success".equals(result.get("status"))) {
                Map<String, Double> metrics = (Map<String, Double>) result.get("metrics");
                Map<String, String> paths = (Map<String, String>) result.get("paths");

                // --- [ 수정: Exercise 조회 로직 삭제 ] ---
                // (이 메서드 시작 부분에서 이미 'exercise' 객체를 조회했으므로 재사용)

                AiModel newModel = new AiModel();
                newModel.setExercise(exercise); // [수정] 미리 조회해둔 exercise 객체 설정
                // --- [ 수정 끝 ] ---

                newModel.setExerciseName(exerciseName);
                newModel.setVersion(version);
                newModel.setAccuracy(metrics.getOrDefault("accuracy", 0.0) * 100);
                newModel.setLoss(metrics.getOrDefault("loss", 0.0));
                newModel.setF1Macro(metrics.getOrDefault("f1_score", 0.0));
                newModel.setH5Path(paths.get("h5"));
                newModel.setTflitePath(paths.get("tflite"));
                newModel.setPlotPath(paths.get("plot"));

                aiModelRepository.save(newModel); // DB 저장

                log.info("AI 훈련 성공 및 DB 저장 완료: {} v{} (Job: {})", exerciseName, version, jobId);

                // --- [ 상태: COMPLETED ] ---
                jobStatus.setStatus("COMPLETED");
                jobStatus.setCompletedAt(LocalDateTime.now());
                trainingJobs.put(jobId, jobStatus);
                // --- [ 상태 업데이트 끝 ] ---

            } else {
                String errorMessage = (String) result.getOrDefault("message", "Unknown error from script.");
                log.error("AI 훈련 스크립트 오류: {} v{} (Job: {}). 메시지: {}", exerciseName, version, jobId, errorMessage);

                // --- [ 상태: FAILED (스크립트 오류) ] ---
                jobStatus.setStatus("FAILED");
                jobStatus.setCompletedAt(LocalDateTime.now());
                jobStatus.setErrorMessage("Script error: " + errorMessage);
                trainingJobs.put(jobId, jobStatus);
                // --- [ 상태 업데이트 끝 ] ---
            }
        } catch (Exception e) {
             log.error("AI 훈련 작업 실패: {} v{} (Job: {}). 원인: {}", exerciseName, version, jobId, e.getMessage(), e);

             // --- [ 상태: FAILED (Java 오류) ] ---
             jobStatus.setStatus("FAILED");
             jobStatus.setCompletedAt(LocalDateTime.now());
             jobStatus.setErrorMessage("Java error: " + e.getMessage());
             trainingJobs.put(jobId, jobStatus);
             // --- [ 상태 업데이트 끝 ] ---
        }
    }

    /**
     * [로직 전면 수정]
     * 특정 AI 모델을 활성화합니다.
     * (AiModel의 is_active 플래그 대신 Exercise 테이블의 ai_model_id를 업데이트합니다.)
     *
     */
    @Transactional
    public AiModel activateModel(Long modelId) {
        // 1. 활성화할 모델을 DB에서 조회합니다.
        AiModel modelToActivate = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));

        // 2. 해당 모델이 속한 '운동 (Exercise)' 엔티티를 찾습니다.
        Exercise exercise = modelToActivate.getExercise();
        if (exercise == null) {
            throw new IllegalStateException("모델 ID " + modelId + "에 연결된 운동(Exercise) 정보가 없습니다.");
        }

        // 3. [핵심] Exercise 엔티티가 참조하는 ai_model_id를 새 모델로 변경합니다.
        exercise.setAiModel(modelToActivate); // (Exercise.java에 추가된 setAiModel() 호출)

        // 4. Exercise 엔티티를 저장하여 변경 사항(ai_model_id)을 DB에 반영합니다.
        exerciseRepository.save(exercise);

        log.info("모델 활성화 완료: {} v{} (ID: {})가 Exercise(ID: {})에 연결되었습니다.",
                modelToActivate.getExerciseName(), modelToActivate.getVersion(), modelId, exercise.getId());

        // 5. 활성화된 모델 정보를 반환합니다.
        return modelToActivate;
    }

    /**
     * [로직 수정]
     * 특정 AI 모델을 파일과 DB에서 모두 삭제합니다.
     * (변경점: is_active 플래그 대신 Exercise에 연결되어 있는지 확인합니다.)
     */
    @Transactional
    public void deleteModel(Long modelId) throws Exception {
        AiModel modelToDelete = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));

        // [수정] modelToDelete.isActive() 대신,
        // 이 모델이 Exercise 테이블의 ai_model_id에 등록(활성화)되어 있는지 확인합니다.
        Exercise exercise = modelToDelete.getExercise();
        if (exercise != null && exercise.getAiModel() != null && exercise.getAiModel().getId().equals(modelId)) {
            throw new IllegalStateException("현재 활성화된 모델(Exercise의 ai_model_id에 연결됨)은 삭제할 수 없습니다. 다른 모델을 먼저 활성화하세요.");
        }

        // --- 이하 파일 삭제 로직은 동일 ---
        try {
            if (modelToDelete.getH5Path() != null) Files.deleteIfExists(Paths.get(aiProjectRoot).resolve(modelToDelete.getH5Path()));
            if (modelToDelete.getTflitePath() != null) Files.deleteIfExists(Paths.get(aiProjectRoot).resolve(modelToDelete.getTflitePath()));
            if (modelToDelete.getPlotPath() != null) Files.deleteIfExists(Paths.get(aiProjectRoot).resolve(modelToDelete.getPlotPath()));
        } catch (IOException e) {
            log.error("모델 파일 삭제 중 오류 발생 (ID: {}): {}", modelId, e.getMessage());
            // 파일 삭제 실패 시 DB 삭제는 계속 진행
        }

        aiModelRepository.deleteById(modelId);
        log.info("모델 삭제 완료: {} v{} (ID: {})", modelToDelete.getExerciseName(), modelToDelete.getVersion(), modelId);
    }

    /**
     * Python 스크립트를 실행하고 마지막 줄 출력을 반환합니다.
     * @param timeoutMinutes 타임아웃 (분)
     * @param command 실행할 명령어 (e.g., "python", "script.py", "arg1")
     * @return 스크립트의 마지막 줄 출력 (JSON 결과로 예상)
     */
    private String executeScript(long timeoutMinutes, String... command) throws IOException, InterruptedException, TimeoutException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(new File(aiProjectRoot));
        processBuilder.redirectErrorStream(true);

        Process process;
        StringBuilder outputLog = new StringBuilder(); // 전체 로그 저장용
        String lastLine = null; // 마지막 줄 저장용
        String resultOutput;

        try {
            log.debug("Executing script with command: {}", List.of(command));
            process = processBuilder.start();

            // UTF-8로 스크립트 출력을 읽습니다.
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    outputLog.append(line).append(System.lineSeparator());
                    if (!line.trim().isEmpty()) {
                        lastLine = line.trim(); // 마지막 비어있지 않은 줄을 저장
                    }
                }
            }

            if (lastLine == null) {
                log.error("Python 스크립트가 아무런 출력을 생성하지 않았습니다. 전체 로그: \n{}", outputLog.toString());
                throw new IOException("Python 스크립트가 아무런 출력을 생성하지 않았습니다.");
            }

            resultOutput = lastLine;
            log.debug("Full Python script output: \n{}", outputLog.toString());

            // 타임아웃 대기
            if (!process.waitFor(timeoutMinutes, TimeUnit.MINUTES)) {
                process.destroyForcibly();
                log.error("Python 스크립트 시간 초과 ({}분)", timeoutMinutes);
                throw new TimeoutException("Python 스크립트 실행 시간이 초과되었습니다 (" + timeoutMinutes + "분).");
            }

            int exitCode = process.exitValue();
            log.debug("Python 스크립트 종료 코드: {}", exitCode);

            // 종료 코드가 0이 아니고, 마지막 줄이 JSON이 아니면 오류로 간주
            if (exitCode != 0 && !resultOutput.startsWith("{")) {
                 log.error("Python 스크립트가 오류를 반환했습니다. (Exit Code: {}). 전체 출력: \n{}", exitCode, outputLog.toString());
                 // JSON 형식의 오류 메시지를 반환하여 상위 호출자가 파싱할 수 있도록 함
                 return "{\"status\": \"error\", \"message\": \"스크립트 실행 실패. 전체 로그를 확인하세요.\"}";
            }

            // 성공했거나, 종료 코드가 0이 아니더라도 JSON 응답을 반환한 경우
            return resultOutput;

        } catch (IOException e) {
            log.error("스크립트 실행 또는 출력 읽기 오류: {}", e.getMessage(), e);
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("스크립트 대기 중 인터럽트 발생: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 현재까지 요청된 모든 학습 작업의 상태 목록을 반환합니다.
     * @return TrainingJobStatus 리스트 (최신순 정렬)
     */
    public List<TrainingJobStatus> getAllTrainingJobs() {
        return trainingJobs.values().stream()
               .sorted(Comparator.comparing(TrainingJobStatus::getCreatedAt).reversed())
               .collect(Collectors.toList());
    }

} // AiTrainingService 클래스 끝