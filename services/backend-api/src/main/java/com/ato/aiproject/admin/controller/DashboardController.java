package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.DashboardResponseDto;
import com.ato.aiproject.admin.service.DashboardService;
import com.ato.aiproject.core.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    /**
     * GET /api/admin/dashboard
     * 대시보드 정보 조회
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponseDto>> getDashboard(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            DashboardResponseDto response = dashboardService.getDashboardData(token);
            
            return ResponseEntity.ok(
                ApiResponse.success("대시보드 정보 조회 성공", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
