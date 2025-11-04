package com.ato.aiproject.admin.controller;
import com.ato.aiproject.core.entity.AiModel;
import com.ato.aiproject.core.repository.AiModelRepository;
import com.ato.aiproject.admin.service.AiTrainingService;
import com.ato.aiproject.admin.dto.TrainingJobStatus; // ⭐️ [ADD] DTO 임포트
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin")
public class AdminAiController {

    @Autowired
    private AiTrainingService aiTrainingService;
    @Autowired
    private AiModelRepository aiModelRepository;

    /**
     * AI 모델 학습 작업을 비동기로 요청
     * ⭐️ [FIX] 설계서 7.5절(AI학습서버 REST API) 기준으로 경로 수정 (train -> training)
     */
    @PostMapping("/training-models") // ⭐️ [FIX] 경로 수정
    public ResponseEntity<?> trainModel(@RequestBody Map<String, String> payload) {
        String exerciseName = payload.get("exerciseName");
        String version = payload.get("version");
        if (exerciseName == null || version == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "exerciseName and version are required."));
        }
        String jobId = UUID.randomUUID().toString(); // 고유 ID 생성
        aiTrainingService.runTrainingTask(exerciseName, version, jobId); // 비동기 호출

        // 202 Accepted 응답 반환 (작업 접수 완료)
        return ResponseEntity.accepted().body(Map.of(
            "message", "AI 모델 학습 작업이 요청되었습니다.",
            "job_id", jobId,
            "status", "PENDING" // ⭐️ [ADD] 설계서 응답 예시 반영
        ));
    }

    /**
     * ⭐️ [ADD] AI 모델 학습 작업 이력 조회 (설계서 7.5절)
     * GET /api/admin/training-models
     */
    @GetMapping("/training-models")
    public ResponseEntity<?> getTrainingJobs() {
        try {
            List<TrainingJobStatus> jobs = aiTrainingService.getAllTrainingJobs();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "result_code", 200,
                "message", "학습 작업 이력 조회 성공",
                "jobs", jobs
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "학습 이력 조회 중 서버 오류 발생: " + e.getMessage()));
        }
    }


    // AI 모델 전체 목록 조회
    @GetMapping("/ai-models")
    public ResponseEntity<?> getAiModels() {
        List<AiModel> models = aiModelRepository.findAll();
        // ⭐️ [FIX] 설계서 응답 형식에 맞게 수정
        return ResponseEntity.ok(Map.of(
            "success", true,
            "result_code", 200,
            "message", "전체 AI 모델 목록 조회 성공",
            "ai_models", models
        ));
    }



    // 특정 AI 모델 상세 정보 조회
    @GetMapping("/ai-models/{modelId}")
    public ResponseEntity<?> getModelDetail(@PathVariable Long modelId) {
        try {
            AiModel model = aiModelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));
            // ⭐️ [FIX] 설계서 응답 형식에 맞게 수정
            return ResponseEntity.ok(Map.of(
                "success", true,
                "result_code", 200,
                "message", "모델 ID " + modelId + "의 상세 정보 조회 성공",
                "model", model
            ));
        } catch (NoSuchElementException e) {
            // 모델 ID가 없을 경우 404 Not Found 응답
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // 그 외 서버 오류 발생 시 500 Internal Server Error 응답
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "모델 조회 중 서버 오류 발생: " + e.getMessage()));
        }
    }

    // 특정 AI 모델을 활성화
    @PostMapping("/ai-models/{modelId}/activate")
    public ResponseEntity<?> activateModel(@PathVariable Long modelId) {
        try {
            AiModel activatedModel = aiTrainingService.activateModel(modelId);
            return ResponseEntity.ok(Map.of(
                "message", "모델 ID " + modelId + "이(가) 성공적으로 활성화되었습니다.",
                "activated_model", activatedModel
            ));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "모델 활성화 중 서버 오류 발생: " + e.getMessage()));
        }
    }

    // 특정 AI 모델을 파일과 DB에서 모두 삭제
    [cite_start]@DeleteMapping("/ai-models/{modelId}") // ⭐️ 설계서 7.5절 [cite: 629] 기준 (ai-models)
    public ResponseEntity<?> deleteModel(@PathVariable Long modelId) {
        try {
            aiTrainingService.deleteModel(modelId);
            return ResponseEntity.ok(Map.of("message", "모델 ID " + modelId + "이(가) 성공적으로 삭제되었습니다."));
        } catch (NoSuchElementException e) {
            // 삭제할 모델 ID가 없을 경우 404 Not Found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            // 활성화된 모델을 삭제하려고 할 경우 409 Conflict
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // 파일 삭제 실패 등 그 외 오류 500 Internal Server Error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "모델 삭제 중 서버 오류 발생: " + e.getMessage()));
        }
    }
}