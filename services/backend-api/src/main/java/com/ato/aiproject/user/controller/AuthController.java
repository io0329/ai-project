package com.ato.aiproject.user.controller;

import com.ato.aiproject.core.dto.ApiResponse;
import com.ato.aiproject.user.dto.SignupRequestDto;
import com.ato.aiproject.user.dto.VerifyEmailRequestDto;
import com.ato.aiproject.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * POST /api/auth/signup
     * 회원가입 API
     */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@Valid @RequestBody SignupRequestDto dto) {
        try {
            authService.signup(dto);
            return ResponseEntity.ok(
                ApiResponse.success("회원가입 요청이 완료되었습니다. 이메일을 확인하여 인증코드를 확인해주세요")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * POST /api/auth/signup/verify-email
     * 이메일 인증 API
     */
    @PostMapping("/signup/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @RequestParam("login_id") String loginId,
            @Valid @RequestBody VerifyEmailRequestDto dto) {
        try {
            authService.verifyEmail(loginId, dto.getCode());
            return ResponseEntity.ok(
                ApiResponse.success("회원가입이 완료되었습니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
