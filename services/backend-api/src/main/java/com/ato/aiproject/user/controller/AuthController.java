package com.ato.aiproject.user.controller;

import com.ato.aiproject.core.dto.ApiResponse;
import com.ato.aiproject.user.dto.*;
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
     * POST /api/auth/check-id
     * 아이디 중복 체크 API
     */
    @PostMapping("/check-id")
    public ResponseEntity<ApiResponse<Void>> checkId(@Valid @RequestBody CheckIdRequestDto dto) {
        try {
            boolean isAvailable = authService.checkIdAvailable(dto.getLogin_id());
            if (isAvailable) {
                return ResponseEntity.ok(
                    ApiResponse.success("사용 가능한 아이디입니다.")
                );
            } else {
                return ResponseEntity.ok(
                    ApiResponse.error(201, "이미 사용중인 아이디입니다.")
                );
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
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
    
    /**
     * POST /api/auth/login
     * 로그인 API
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(@Valid @RequestBody LoginRequestDto dto) {
        try {
            LoginResponseDto response = authService.login(dto.getLogin_id(), dto.getPassword());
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
     * POST /api/auth/logout
     * 로그아웃 API
     * (JWT는 stateless이므로 클라이언트에서 토큰 삭제)
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // 토큰 유효성 검증
            authService.logout(token);
            
            return ResponseEntity.ok(
                ApiResponse.success("성공적으로 로그아웃되었습니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * POST /api/auth/find-id
     * 아이디 찾기 - 이메일로 인증 코드 전송
     */
    @PostMapping("/find-id")
    public ResponseEntity<ApiResponse<Void>> findId(@Valid @RequestBody FindIdRequestDto dto) {
        try {
            authService.findIdSendCode(dto.getEmail());
            return ResponseEntity.ok(
                ApiResponse.success("아이디 찾기 요청이 완료되었습니다. 이메일을 확인하여 인증코드를 확인해주세요")
            );
        } catch (Exception e) {
            return ResponseEntity.ok(
                ApiResponse.error(201, e.getMessage())
            );
        }
    }
    
    /**
     * POST /api/auth/find-id/verify-email
     * 아이디 찾기 - 인증 코드 확인
     */
    @PostMapping("/find-id/verify-email")
    public ResponseEntity<FindIdCustomResponseDto> findIdVerifyEmail(
            @RequestParam("email") String email,
            @Valid @RequestBody FindIdVerifyRequestDto dto) {
        try {
            FindIdResponseDto response = authService.findIdVerifyCode(email, dto.getCode());
            
            // 커스텀 응답 형식 생성
            FindIdCustomResponseDto customResponse = FindIdCustomResponseDto.builder()
                    .success(true)
                    .resultCode(201)
                    .message("아이디 찾기가 완료되었습니다.")
                    .loginId(response.getLogin_id())
                    .build();
            
            return ResponseEntity.ok(customResponse);
        } catch (Exception e) {
            FindIdCustomResponseDto errorResponse = FindIdCustomResponseDto.builder()
                    .success(false)
                    .resultCode(400)
                    .message(e.getMessage())
                    .loginId(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * POST /api/user/password-reset/request
     * 비밀번호 재설정 - 이메일로 인증 코드 전송
     */
    @PostMapping("/password-reset/request")
    public ResponseEntity<ApiResponse<Void>> passwordResetRequest(@Valid @RequestBody PasswordResetRequestDto dto) {
        try {
            authService.passwordResetSendCode(dto.getLogin_id(), dto.getEmail());
            return ResponseEntity.ok(
                ApiResponse.success("비밀번호 재설정 이메일을 발송했습니다. 메일함을 확인해주세요.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }

    /**
     * POST /api/user/password-reset/request/verify-email
     * 비밀번호 재설정 - 인증 코드 확인
     */
    @PostMapping("/password-reset/request/verify-email")
    public ResponseEntity<ApiResponse<Void>> passwordResetVerifyEmail(
            @RequestParam("login_id") String loginId,
            @RequestParam("email") String email,
            @Valid @RequestBody PasswordResetVerifyDto dto) {
        try {
            authService.passwordResetVerifyCode(loginId, email, dto.getCode());
            return ResponseEntity.ok(
                ApiResponse.success("비밀번호 재설정 인증이 완료되었습니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }

    /**
     * POST /api/user/password-reset/confirm
     * 비밀번호 재설정 - 새 비밀번호로 변경
     */
    @PostMapping("/password-reset/confirm")
    public ResponseEntity<ApiResponse<Void>> passwordResetConfirm(
            @RequestParam("login_id") String loginId,
            @RequestParam("email") String email,
            @Valid @RequestBody PasswordResetConfirmDto dto) {
        try {
            authService.passwordResetConfirm(loginId, email, dto.getNewPassword(), dto.getConfirmPassword());
            return ResponseEntity.ok(
                ApiResponse.success("비밀번호가 성공적으로 변경되었습니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
