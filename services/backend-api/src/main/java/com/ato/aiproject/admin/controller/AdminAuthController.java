package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.AdminLoginRequestDto;
import com.ato.aiproject.admin.dto.AdminLoginResponseDto;
import com.ato.aiproject.admin.service.AdminAuthService;
import com.ato.aiproject.core.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {
    
    private final AdminAuthService adminAuthService;
    
    /**
     * POST /api/admin/auth/login
     * 관리자 로그인
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AdminLoginResponseDto>> login(
            @Valid @RequestBody AdminLoginRequestDto dto) {
        try {
            AdminLoginResponseDto response = adminAuthService.login(dto.getLogin_id(), dto.getPassword());
            return ResponseEntity.ok(
                ApiResponse.success("로그인에 성공했습니다.", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * POST /api/admin/auth/logout
     * 관리자 로그아웃
     * (JWT는 stateless이므로 클라이언트에서 토큰 삭제)
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // 토큰 유효성 검증
            adminAuthService.logout(token);
            
            return ResponseEntity.ok(
                ApiResponse.success("성공적으로 로그아웃되었습니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
