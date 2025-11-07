package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.TrainingJobStatus; // ⭐️ DTO 임포트
import com.ato.aiproject.admin.service.AiTrainingService;
import com.ato.aiproject.core.entity.AiModel;
import com.ato.aiproject.core.repository.AiModelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ato.aiproject.core.entity.Exercise; // [추가]
import com.ato.aiproject.core.repository.ExerciseRepository; // [
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminAiController {

    @Autowired
    private AiTrainingService aiTrainingService;
    @Autowired
    private AiModelRepository aiModelRepository;
    @Autowired
    private ExerciseRepository exerciseRepository;

    /**
     * AI 모델 학습 작업을 비동기로 요청
     * (설계서 7.5절 기준 경로)
     */
    @PostMapping("/training-models")
    public ResponseEntity<?> trainModel(@RequestBody Map<String, Object> payload) {

        // [수정] exerciseId를 Object로 받고 타입 확인
        Object exerciseIdObj = payload.get("exerciseId");
        String version = (String) payload.get("version");

        if (exerciseIdObj == null || version == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "exerciseId and version are required."));
        }

        Long exerciseId;
        try {
            if (exerciseIdObj instanceof Integer) {
                // JSON에서 숫자는 기본적으로 Integer로 파싱됨
                exerciseId = ((Integer) exerciseIdObj).longValue();
            } else {
                // 혹시 문자열로 와도 호환되도록 처리
                exerciseId = Long.parseLong(exerciseIdObj.toString());
            }
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "exerciseId must be a valid number."));
        }
        // [수정 끝]

        String jobId = UUID.randomUUID().toString(); // 고유 ID 생성

        // [수정] exerciseId (Long)를 서비스로 전달합니다.
        aiTrainingService.runTrainingTask(exerciseId, version, jobId); // 비동기 호출

        // --- [수정] Map.of()로 감싸서 구문 오류 해결 ---
        // 202 Accepted 응답 반환 (작업 접수 완료)
        return ResponseEntity.accepted().body(Map.of(
                "message", "AI 모델 학습 작업이 요청되었습니다.",
                "job_id", jobId,
                "status", "PENDING"
        ));
        // --- [수정 끝] ---
    }

    /**
     * AI 모델 학습 작업 이력 조회 (설계서 7.5절)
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
        // 1. AI 모델 목록 전체를 가져옵니다. (JSON 변환 시 'exercise' 필드는 무시됨)
        List<AiModel> models = aiModelRepository.findAll();

        // 2. "활성화" 상태를 확인하기 위해 'Exercise' 목록 전체를 가져옵니다.
        // (JSON 변환 시 'aiModel' 필드는 무시됨)
        List<Exercise> exercises = exerciseRepository.findAll();

        // 3. 두 목록을 모두 Map에 담아 React로 보냅니다.
        return ResponseEntity.ok(Map.of(
                "success", true,
                "result_code", 200,
                "message", "전체 AI 모델 목록 조회 성공",
                "ai_models", models,    // "대기" 상태 판별용
                "exercises", exercises  // "운영 중" 상태 판별용
        ));
    }
    @GetMapping("/ai-models/{modelId}")
    public ResponseEntity<?> getModelDetail(@PathVariable Long modelId) {
        try {
            AiModel model = aiModelRepository.findById(modelId)
                    .orElseThrow(() -> new NoSuchElementException("모델 ID " + modelId + "을(를) 찾을 수 없습니다."));
            // 설계서 응답 형식에 맞게 수정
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
            // [수정] 로직이 변경되었지만 컨트롤러는 동일합니다.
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
    @DeleteMapping("/ai-models/{modelId}")
    public ResponseEntity<?> deleteModel(@PathVariable Long modelId) {
        try {
            // [수정] 로직이 변경되었지만 컨트롤러는 동일합니다.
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