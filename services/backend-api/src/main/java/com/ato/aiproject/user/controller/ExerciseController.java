package com.ato.aiproject.user.controller;

import com.ato.aiproject.core.dto.ApiResponse;
import com.ato.aiproject.user.dto.*;
import com.ato.aiproject.user.service.ExerciseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class ExerciseController {
    
    private final ExerciseService exerciseService;
    
    /**
     * GET /api/users/me/records
     * 운동 기록 목록 조회
     */
    @GetMapping("/records")
    public ResponseEntity<ApiResponse<ExerciseRecordsResponseDto>> getExerciseRecords(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "exercise_id", required = false) Long exerciseId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // page 파라미터 처리 (1부터 시작하는 페이지를 0부터 시작하도록 변환)
            Integer pageIndex = null;
            if (page != null) {
                pageIndex = page < 1 ? 0 : page - 1;
            }
            
            ExerciseRecordsResponseDto response = exerciseService.getExerciseRecords(token, pageIndex, exerciseId);
            
            return ResponseEntity.ok(
                ApiResponse.success("운동 기록 목록 조회 성공", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * GET /api/users/me/stats
     * 기간별 운동 통계 조회
     */
    @GetMapping("/stats")
    public ResponseEntity<StatsCustomResponseDto> getExerciseStats(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("period") String period,
            @RequestParam(value = "exercise_id", required = false) Long exerciseId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            ExerciseStatsResponseDto response = exerciseService.getExerciseStats(token, period, exerciseId);
            
            // 커스텀 응답 형식 생성
            StatsCustomResponseDto customResponse = StatsCustomResponseDto.builder()
                    .success(true)
                    .result_code(200)
                    .message("주간 통계 조회 성공")
                    .type(response.getType())
                    .period(response.getPeriod())
                    .stats_data(response.getStats_data())
                    .build();
            
            return ResponseEntity.ok(customResponse);
        } catch (Exception e) {
            StatsCustomResponseDto errorResponse = StatsCustomResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .type(null)
                    .period(null)
                    .stats_data(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * GET /api/users/me/exercises
     * 운동 목록 조회
     */
    @GetMapping("/exercises")
    public ResponseEntity<ExercisesCustomResponseDto> getExercises(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "category", required = false) String category) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            ExercisesResponseDto response = exerciseService.getExercises(token, category);
            
            // 커스텀 응답 형식 생성
            ExercisesCustomResponseDto customResponse = ExercisesCustomResponseDto.builder()
                    .success(true)
                    .result_code(200)
                    .message("운동 목록 조회 성공")
                    .exercises(response.getExercises())
                    .build();
            
            return ResponseEntity.ok(customResponse);
        } catch (Exception e) {
            ExercisesCustomResponseDto errorResponse = ExercisesCustomResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .exercises(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * POST /api/users/me/records
     * 운동 측정 결과 저장
     */
    @PostMapping("/records")
    public ResponseEntity<RecordResponseDto> saveExerciseRecord(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody RecordRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            RecordResponseDto response = exerciseService.saveExerciseRecord(token, dto);
            
            return ResponseEntity.status(201).body(response);
        } catch (Exception e) {
            RecordResponseDto errorResponse = RecordResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .data(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
