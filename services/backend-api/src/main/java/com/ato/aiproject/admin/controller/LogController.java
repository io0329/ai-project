package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.ActivityLogResponseDto;
import com.ato.aiproject.admin.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
public class LogController {
    
    private final LogService logService;
    
    /**
     * GET /api/admin/logs/activities
     * 활동 로그 조회 (관리자 작업 이력)
     */
    @GetMapping("/activities")
    public ResponseEntity<ActivityLogResponseDto> getActivityLogs(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "admin_id", required = false) Long adminId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            ActivityLogResponseDto response = logService.getActivityLogs(token, page, adminId);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ActivityLogResponseDto errorResponse = ActivityLogResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .data(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
