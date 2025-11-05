package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.ExerciseSelectionStatsResponseDto;
import com.ato.aiproject.admin.service.AdminStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatController {
    
    private final AdminStatsService adminStatsService;
    
    /**
     * GET /api/admin/stats/exercise-selection
     * 운동 선택 통계 조회
     */
    @GetMapping("/exercise-selection")
    public ResponseEntity<ExerciseSelectionStatsResponseDto> getExerciseSelectionStats(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "start_date", required = false) String startDate,
            @RequestParam(value = "end_date", required = false) String endDate) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            AdminStatsService.ExerciseSelectionStatsResult result = 
                    adminStatsService.getExerciseSelectionStats(token, startDate, endDate);
            
            ExerciseSelectionStatsResponseDto.StatsDataDto statsData = 
                    ExerciseSelectionStatsResponseDto.StatsDataDto.builder()
                            .period(result.getPeriod())
                            .selection_stats(result.getStats())
                            .build();
            
            ExerciseSelectionStatsResponseDto response = ExerciseSelectionStatsResponseDto.builder()
                    .success(true)
                    .result_code(200)
                    .message("운동 선택 통계 조회 성공")
                    .stats_data(statsData)
                    .build();
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ExerciseSelectionStatsResponseDto errorResponse = ExerciseSelectionStatsResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .stats_data(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
