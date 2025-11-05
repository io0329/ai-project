package com.ato.aiproject.user.controller;

import com.ato.aiproject.core.dto.ApiResponse;
import com.ato.aiproject.user.dto.ExerciseRecordsResponseDto;
import com.ato.aiproject.user.dto.RecordDataDto;
import com.ato.aiproject.user.dto.RecordRequestDto;
import com.ato.aiproject.user.dto.RecordResponseDto;
import com.ato.aiproject.user.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class RecordController {
    
    private final RecordService recordService;
    
    /**
     * GET /api/users/me/records
     * 운동 기록 목록 조회
     */
    @GetMapping("/records")
    public ResponseEntity<ApiResponse<ExerciseRecordsResponseDto>> getRecords(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "exercise_id", required = false) Long exerciseId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // page가 null이면 전체 조회, 있으면 해당 페이지 조회
            Integer pageIndex = null;
            if (page != null) {
                // 페이지는 0부터 시작하지만 사용자 입력은 1부터 시작할 수 있으므로 처리
                pageIndex = page < 1 ? 0 : page - 1;
            }
            
            ExerciseRecordsResponseDto response = recordService.getExerciseRecords(token, pageIndex, exerciseId);
            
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
     * POST /api/users/me/records
     * 운동 기록 저장
     */
    @PostMapping("/records")
    public ResponseEntity<RecordResponseDto> saveRecord(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody RecordRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // 운동 기록 저장
            RecordDataDto data = recordService.saveExerciseRecord(token, dto);
            
            // 커스텀 응답 생성
            RecordResponseDto response = RecordResponseDto.builder()
                    .success(true)
                    .result_code(201)
                    .message("운동 기록이 성공적으로 저장되었습니다.")
                    .data(data)
                    .build();
            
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
