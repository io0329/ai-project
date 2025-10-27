package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.*;
import com.ato.aiproject.admin.service.AdminExerciseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/exercises")
@RequiredArgsConstructor
public class AdminExerciseController {

    private final AdminExerciseService adminExerciseService;

    /**
     * GET /api/admin/exercises
     * 전체 운동 목록 조회
     */
    @GetMapping
    public ResponseEntity<AdminExercisesResponseDto> getAllExercises(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");

            AdminExercisesResponseDto response = adminExerciseService.getAllExercises(token, page);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            AdminExercisesResponseDto errorResponse = AdminExercisesResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .data(null)
                    .build();

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * GET /api/admin/exercises/{exerciseId}
     * 특정 운동 상세 정보 조회
     */
    @GetMapping("/{exerciseId}")
    public ResponseEntity<AdminExerciseDetailResponseDto> getExerciseDetail(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long exerciseId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");

            AdminExerciseDetailResponseDto response = adminExerciseService.getExerciseDetail(token, exerciseId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            AdminExerciseDetailResponseDto errorResponse = AdminExerciseDetailResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .exercise_detail(null)
                    .build();

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * POST /api/admin/exercises
     * 신규 운동 추가
     */
    @PostMapping
    public ResponseEntity<CreateExerciseResponseDto> createExercise(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreateExerciseRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");

            CreateExerciseResponseDto response = adminExerciseService.createExercise(token, dto);

            return ResponseEntity.status(201).body(response);
        } catch (Exception e) {
            CreateExerciseResponseDto errorResponse = CreateExerciseResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .data(null)
                    .build();

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * PUT /api/admin/exercises/{exerciseId}
     * 운동 정보 수정
     */
    @PutMapping("/{exerciseId}")
    public ResponseEntity<UpdateExerciseResponseDto> updateExercise(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long exerciseId,
            @RequestBody UpdateExerciseRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");

            UpdateExerciseResponseDto response = adminExerciseService.updateExercise(token, exerciseId, dto);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            UpdateExerciseResponseDto errorResponse = UpdateExerciseResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .data(null)
                    .build();

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * DELETE /api/admin/exercises/{exerciseId}
     * 운동 삭제
     */
    @DeleteMapping("/{exerciseId}")
    public ResponseEntity<DeleteExerciseResponseDto> deleteExercise(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long exerciseId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");

            DeleteExerciseResponseDto response = adminExerciseService.deleteExercise(token, exerciseId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            DeleteExerciseResponseDto errorResponse = DeleteExerciseResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .build();

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
