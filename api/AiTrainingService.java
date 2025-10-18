package com.ato.project.service;

import com.ato.project.model.AiModel;
import com.ato.project.repository.AiModelRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AiTrainingService {

    @Autowired
    private AiModelRepository aiModelRepository;
    private final String aiProjectRoot = "/home/t25215/v0.5src/ai-proejct/";

    @Async
    public void runTrainingTask(String exerciseName, String version, String jobId) {
        try {
            // (필요 시) 훈련 작업 상태를 별도 테이블에 'IN_PROGRESS'로 기록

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
                // (필요 시) 훈련 작업 상태를 'COMPLETED'로 업데이트
            } else {
                throw new RuntimeException("AI script returned an error: " + result.get("message"));
            }
        } catch (Exception e) {
            // (필요 시) 훈련 작업 상태를 'FAILED'로 업데이트하고, 에러 로그 기록
        }
    }

    private String executeScript(long timeoutMinutes, String... command) throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(new File(aiProjectRoot));
        Process process = processBuilder.start();

        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) { result.append(line); }
        }

        boolean finished = process.waitFor(timeoutMinutes, TimeUnit.MINUTES);
        if (!finished || process.exitValue() != 0) {
            StringBuilder errorResult = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) { errorResult.append(line); }
            }
            throw new RuntimeException("AI 스크립트 실행 실패: " + errorResult.toString());
        }
        return result.toString();
    }
}