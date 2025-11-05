package com.ato.aiproject.user.controller;

import com.ato.aiproject.user.dto.ExerciseStatsResponseDto;
import com.ato.aiproject.user.dto.StatsCustomResponseDto;
import com.ato.aiproject.user.service.StatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class StatController {
    
    private final StatService statService;
    
    /**
     * GET /api/users/me/stats
     * 운동 통계 조회 (주간/월간)
     */
    @GetMapping("/stats")
    public ResponseEntity<StatsCustomResponseDto> getStats(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "period", required = true) String period,
            @RequestParam(value = "exercise_id", required = false) Long exerciseId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // 통계 조회
            ExerciseStatsResponseDto stats = statService.getExerciseStats(token, period, exerciseId);
            
            // 커스텀 응답 생성
            StatsCustomResponseDto response = StatsCustomResponseDto.builder()
                    .success(true)
                    .result_code(200)
                    .message("주간 통계 조회 성공")
                    .type(stats.getType())
                    .period(stats.getPeriod())
                    .stats_data(stats.getStats_data())
                    .build();
            
            // 메시지 동적 생성
            if ("weekly".equalsIgnoreCase(period)) {
                response.setMessage("주간 통계 조회 성공");
            } else if ("monthly".equalsIgnoreCase(period)) {
                response.setMessage("월간 통계 조회 성공");
            }
            
            return ResponseEntity.ok(response);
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
}
