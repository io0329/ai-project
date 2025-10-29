package com.ato.aiproject.admin.service;

import com.ato.aiproject.core.entity.AiModel;
import com.ato.aiproject.core.repository.AiModelRepository;
import com.ato.aiproject.core.entity.Exercise; // Exercise 임포트 추가
import com.ato.aiproject.core.repository.ExerciseRepository; // ExerciseRepository 임포트 추가
import com.ato.aiproject.admin.dto.TrainingJobStatus; // TrainingJobStatus DTO 임포트 추가 (경로 확인 필요)
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime; // LocalDateTime 임포트 추가
import java.util.Collection; // Collection 임포트 추가
import java.util.Comparator; // Comparator 임포트 추가
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap; // ConcurrentHashMap 임포트 추가
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors; // Collectors 임포트 추가

@Service
public class AiTrainingService {

    private static final Logger log = LoggerFactory.getLogger(AiTrainingService.class);

    @Autowired
    private AiModelRepository aiModelRepository;

    // --- [ ExerciseRepository 주입 추가 ] ---
    @Autowired
    private ExerciseRepository exerciseRepository;
    // --- [ 주입 추가 끝 ] ---

    @Value("${ai.project.root}")
    private String aiProjectRoot;
    @Value("${ai.script.python-command}")
    private String pythonCommand;
    @Value("${ai.script.train-path}")
    private String trainScriptPath;

    // --- [ 학습 작업 상태 저장을 위한 Map 추가 ] ---
    private final Map<String, TrainingJobStatus> trainingJobs = new ConcurrentHashMap<>();
    // --- [ Map 추가 끝 ] ---

    @Async
    public void runTrainingTask(String exerciseName, String version, String jobId) {
        // --- [ 작업 상태 초기화 ] ---
        TrainingJobStatus jobStatus = new TrainingJobStatus(jobId, exerciseName, version);
        trainingJobs.put(jobId, jobStatus);
        // --- [ 초기화 끝 ] ---

        try {
            // --- [ 상태: RUNNING ] ---
            jobStatus.setStatus("RUNNING");
            trainingJobs.put(jobId, jobStatus); // 상태 업데이트

            String scriptFullPath = trainScriptPath;
            log.info("AI 훈련 시작: Command=[{}], Script=[{}], JobID=[{}]", pythonCommand, scriptFullPath, jobId);

            String resultJson = executeScript(60, pythonCommand, scriptFullPath, exerciseName, jobId);
            log.debug("AI 스크립트 결과 (JSON): {}", resultJson);

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> result = objectMapper.readValue(resultJson, Map.class);

            if ("success".equals(result.get("status"))) {
                Map<String, Double> metrics = (Map<String, Double>) result.get("metrics");
                Map<String, String> paths = (Map<String, String>) result.get("paths");

                // --- [ 수정: Exercise 조회 및 설정 로직 ] ---
                Exercise exercise = exerciseRepository.findByName(exerciseName)
                        .orElseThrow(() -> new NoSuchElementException("DB에 '" + exerciseName + "' 이름의 운동('exercises' 테이블)이 존재하지 않습니다."));

                AiModel newModel = new AiModel();
                newModel.setExercise(exercise); // 부모 Exercise 설정
                // --- [ 수정 끝 ] ---

                newModel.setExerciseName(exerciseName); // exerciseName도 저장
                newModel.setVersion(version);
                newModel.setAccuracy(metrics.getOrDefault("accuracy", 0.0) * 100);
                newModel.setLoss(metrics.getOrDefault("loss", 0.0));
                newModel.setF1Macro(metrics.getOrDefault("f1_score", 0.0));
                newModel.setH5Path(paths.get("h5")); // AiModel 엔티티의 Setter 이름 확인
                newModel.setTflitePath(paths.get("tflite")); // AiModel 엔티티의 Setter 이름 확인
                newModel.setPlotPath(paths.get("plot")); // AiModel 엔티티의 Setter 이름 확인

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

    @Transactional
    public AiModel activateModel(Long modelId) {
        AiModel modelToActivate = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));

        // exerciseName 대신 Exercise 객체로 조회하도록 수정 고려 (더 안전함)
        List<AiModel> allModelsForExercise = aiModelRepository.findByExercise(modelToActivate.getExercise());
        // 또는 기존 방식 유지: List<AiModel> allModelsForExercise = aiModelRepository.findByExerciseName(modelToActivate.getExerciseName());

        for (AiModel model : allModelsForExercise) {
            model.setActive(false);
        }
        // saveAll 대신 각 엔티티의 상태 변경 후 activateModel만 저장해도 JPA가 처리 가능
        // aiModelRepository.saveAll(allModelsForExercise); // 주석 처리 가능

        modelToActivate.setActive(true);
        log.info("모델 활성화 완료: {} v{} (ID: {})", modelToActivate.getExerciseName(), modelToActivate.getVersion(), modelId);
        return aiModelRepository.save(modelToActivate); // 변경된 상태 저장
    }

    @Transactional
    public void deleteModel(Long modelId) throws Exception {
        AiModel modelToDelete = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));

        if (modelToDelete.isActive()) {
            throw new IllegalStateException("활성화된 모델은 삭제할 수 없습니다. 다른 모델을 먼저 활성화하세요.");
        }

        // 경로 조합 방식 변경: Paths.get(aiProjectRoot).resolve(...) 사용 권장
        // 주의: getH5Path() 등이 반환하는 값이 상대 경로여야 함 (예: "ai/models/saved_models/...")
        try {
            if (modelToDelete.getH5Path() != null) Files.deleteIfExists(Paths.get(aiProjectRoot).resolve(modelToDelete.getH5Path()));
            if (modelToDelete.getTflitePath() != null) Files.deleteIfExists(Paths.get(aiProjectRoot).resolve(modelToDelete.getTflitePath()));
            if (modelToDelete.getPlotPath() != null) Files.deleteIfExists(Paths.get(aiProjectRoot).resolve(modelToDelete.getPlotPath()));
        } catch (IOException e) {
            log.error("모델 파일 삭제 중 오류 발생 (ID: {}): {}", modelId, e.getMessage());
            // 파일 삭제 실패 시 DB 삭제를 진행할지 결정 필요 (현재는 진행함)
        }

        aiModelRepository.deleteById(modelId);
        log.info("모델 삭제 완료: {} v{} (ID: {})", modelToDelete.getExerciseName(), modelToDelete.getVersion(), modelId);
    }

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

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    outputLog.append(line).append(System.lineSeparator());
                    if (!line.trim().isEmpty()) {
                        lastLine = line.trim();
                    }
                }
            }

            if (lastLine == null) {
                log.error("Python 스크립트가 아무런 출력을 생성하지 않았습니다. 전체 로그: \n{}", outputLog.toString());
                throw new IOException("Python 스크립트가 아무런 출력을 생성하지 않았습니다.");
            }

            resultOutput = lastLine;
            log.debug("Full Python script output: \n{}", outputLog.toString());

            if (!process.waitFor(timeoutMinutes, TimeUnit.MINUTES)) {
                process.destroyForcibly();
                log.error("Python 스크립트 시간 초과 ({}분)", timeoutMinutes);
                throw new TimeoutException("Python 스크립트 실행 시간이 초과되었습니다 (" + timeoutMinutes + "분).");
            }

            int exitCode = process.exitValue();
            log.debug("Python 스크립트 종료 코드: {}", exitCode);

            if (exitCode != 0 && !resultOutput.startsWith("{")) {
                 log.error("Python 스크립트가 오류를 반환했습니다. (Exit Code: {}). 전체 출력: \n{}", exitCode, outputLog.toString());
                 return "{\"status\": \"error\", \"message\": \"스크립트 실행 실패. 전체 로그를 확인하세요.\"}";
            }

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

    // --- [ 학습 작업 목록 조회 메서드 추가 ] ---
    public List<TrainingJobStatus> getAllTrainingJobs() {
        return trainingJobs.values().stream()
               .sorted(Comparator.comparing(TrainingJobStatus::getCreatedAt).reversed())
               .collect(Collectors.toList());
    }
    // --- [ 메서드 추가 끝 ] ---

} // AiTrainingService 클래스 끝