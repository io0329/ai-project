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
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin")
public class AdminAiController {

    @Autowired
    private AiTrainingService aiTrainingService;
    @Autowired
    private AiModelRepository aiModelRepository;

    // [기존 기능] AI 모델 학습 작업을 비동기로 요청
    @PostMapping("/train-models")
    public ResponseEntity<?> trainModel(@RequestBody Map<String, String> payload) {
        // (이전 답변과 동일)
    }

    // [기존 기능] AI 모델 전체 목록 조회
    @GetMapping("/ai-models")
    public ResponseEntity<?> getAiModels() {
        // (이전 답변과 동일)
    }

    // [기존 기능] 특정 AI 모델 상세 정보 조회
    @GetMapping("/ai-models/{modelId}")
    public ResponseEntity<?> getModelDetail(@PathVariable Long modelId) {
        // (이전 답변과 동일)
    }

    /**
     * [추가된 기능] POST /api/admin/ai-models/{modelId}/activate
     * 특정 AI 모델을 활성화합니다.
     */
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

    /**
     * [수정된 기능] DELETE /api/admin/ai-models/{modelId}
     * 특정 AI 모델을 파일과 DB에서 모두 삭제합니다.
     */
    @DeleteMapping("/ai-models/{modelId}")
    public ResponseEntity<?> deleteModel(@PathVariable Long modelId) {
        try {
            aiTrainingService.deleteModel(modelId);
            return ResponseEntity.ok(Map.of("message", "모델 ID " + modelId + "이(가) 성공적으로 삭제되었습니다."));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "모델 삭제 중 서버 오류 발생: " + e.getMessage()));
        }
    }
}