package com.ato.aiproject.user.controller;

import com.ato.aiproject.user.dto.ExercisesCustomResponseDto;
import com.ato.aiproject.user.dto.ExercisesResponseDto;
import com.ato.aiproject.user.service.ExerciseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;

    /**
     * GET /api/users/me/exercises
     * 운동 목록 조회 (전체 운동 + 해금 여부)
     */
    @GetMapping("/exercises")
    public ResponseEntity<ExercisesCustomResponseDto> getExercises(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            ExercisesResponseDto response = exerciseService.getExercises(token);
            
            return ResponseEntity.ok(
                ExercisesCustomResponseDto.success("운동 목록 조회 성공", response.getExercises())
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ExercisesCustomResponseDto.error(400, e.getMessage())
            );
        }
    }
}
