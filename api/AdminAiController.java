package com.ato.project.controller;

import com.ato.project.model.AiModel;
import com.ato.project.repository.AiModelRepository;
import com.ato.project.service.AiTrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminAiController {

    @Autowired
    private AiTrainingService aiTrainingService;
    @Autowired
    private AiModelRepository aiModelRepository;

    /**
     * POST /api/admin/train-models
     * AI 모델 학습 작업을 비동기로 요청합니다.
     */
    @PostMapping("/train-models")
    public ResponseEntity<?> trainModel(@RequestBody Map<String, String> payload) {
        String exerciseName = payload.get("exercise_name");
        String version = payload.get("version");
        if (exerciseName == null || version == null) {
            return ResponseEntity.badRequest().body("{\"error\": \"exercise_name과 version이 필요합니다.\"}");
        }

        String jobId = UUID.randomUUID().toString();
        aiTrainingService.runTrainingTask(exerciseName, version, jobId);

        Map<String, String> jobInfo = Map.of("job_id", jobId, "status", "PENDING");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("job", jobInfo));
    }

    /**
     * GET /api/admin/ai-models
     * AI 모델 전체 목록을 조회합니다.
     */
    @GetMapping("/ai-models")
    public ResponseEntity<?> getAiModels() {
        List<AiModel> models = aiModelRepository.findAll();
        return ResponseEntity.ok(Map.of("ai_models", models));
    }

    /**
     * GET /api/admin/ai-models/{modelId}
     * 특정 AI 모델의 상세 정보를 조회합니다.
     */
    @GetMapping("/ai-models/{modelId}")
    public ResponseEntity<?> getModelDetail(@PathVariable Long modelId) {
        return aiModelRepository.findById(modelId)
                .map(model -> ResponseEntity.ok(Map.of("model", model)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "모델 ID " + modelId + "을(를) 찾을 수 없습니다.")));
    }

    /**
     * DELETE /api/admin/ai-models/{modelId}
     * 특정 AI 모델을 삭제합니다. (파일 삭제 로직은 Service 계층에 추가 구현 필요)
     */
    @DeleteMapping("/ai-models/{modelId}")
    public ResponseEntity<?> deleteModel(@PathVariable Long modelId) {
        if (!aiModelRepository.existsById(modelId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "모델 ID " + modelId + "을(를) 찾을 수 없습니다.")));
        }
        aiModelRepository.deleteById(modelId);
        return ResponseEntity.ok(Map.of("message", "모델 ID " + modelId + "이(가) 성공적으로 삭제되었습니다."));
    }
}