package com.ato.project.service;

import com.ato.project.model.AiModel;
import com.ato.project.repository.AiModelRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;

@Service
public class AiTrainingService {

    @Autowired
    private AiModelRepository aiModelRepository;

    private final String aiProjectRoot = "/home/t25215/v0.5src/ai-proejct/";

    /**
     * [기존 기능] 비동기로 AI 모델 훈련을 실행합니다.
     */
    @Async
    public void runTrainingTask(String exerciseName, String version, String jobId) {
        // (이전 답변과 동일한 훈련 실행 코드)
        try {
            String scriptPath = aiProjectRoot + "scripts/training/train_single_model.py";
            String resultJson = executeScript(60, "python", scriptPath, exerciseName, jobId);

            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> result = objectMapper.readValue(resultJson, Map.class);

            if ("success".equals(result.get("status"))) {
                Map<String, Double> metrics = (Map<String, Double>) result.get("metrics");
                Map<String, String> paths = (Map<String, String>) result.get("paths");

                AiModel newModel = new AiModel();
                newModel.setExerciseName(exerciseName);
                newModel.setVersion(version);
                newModel.setAccuracy(metrics.get("accuracy") * 100);
                newModel.setLoss(metrics.get("loss"));
                newModel.setF1Macro(metrics.get("f1_score"));
                newModel.setH5Path(paths.get("h5"));
                newModel.setTflitePath(paths.get("tflite"));
                newModel.setPlotPath(paths.get("plot"));
                aiModelRepository.save(newModel);
            } else {
                throw new RuntimeException("AI script returned an error: " + result.get("message"));
            }
        } catch (Exception e) {
            // (에러 로그 기록 로직)
        }
    }

    /**
     * [추가된 기능] 특정 버전의 모델을 활성화합니다.
     * @param modelId 활성화할 모델의 ID
     */
    @Transactional
    public AiModel activateModel(Long modelId) {
        // 1. 활성화할 모델 조회
        AiModel modelToActivate = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));

        // 2. 해당 운동의 모든 모델을 조회하여 비활성화
        List<AiModel> allModelsForExercise = aiModelRepository.findByExerciseName(modelToActivate.getExerciseName());
        for (AiModel model : allModelsForExercise) {
            model.setActive(false);
        }
        aiModelRepository.saveAll(allModelsForExercise);

        // 3. 선택된 모델만 활성화
        modelToActivate.setActive(true);
        return aiModelRepository.save(modelToActivate);
    }

    /**
     * [추가된 기능] 특정 버전의 모델 파일과 DB 기록을 모두 삭제합니다.
     * @param modelId 삭제할 모델의 ID
     */
    @Transactional
    public void deleteModel(Long modelId) throws Exception {
        // 1. DB에서 모델 정보 조회
        AiModel modelToDelete = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));

        // 2. 활성화된 모델은 삭제 방지
        if (modelToDelete.isActive()) {
            throw new IllegalStateException("활성화된 모델은 삭제할 수 없습니다. 다른 모델을 먼저 활성화하세요.");
        }

        // 3. 서버에 저장된 실제 파일들(keras, tflite, png) 삭제
        Files.deleteIfExists(Paths.get(aiProjectRoot + modelToDelete.getH5Path()));
        Files.deleteIfExists(Paths.get(aiProjectRoot + modelToDelete.getTflitePath()));
        Files.deleteIfExists(Paths.get(aiProjectRoot + modelToDelete.getPlotPath()));

        // 4. DB에서 해당 모델 기록 삭제
        aiModelRepository.deleteById(modelId);
    }

    // [기존 기능] Python 스크립트 실행 공통 메서드
    private String executeScript(long timeoutMinutes, String... command) throws Exception {
        // (이전 답변과 동일한 ProcessBuilder 실행 코드)
    }
}