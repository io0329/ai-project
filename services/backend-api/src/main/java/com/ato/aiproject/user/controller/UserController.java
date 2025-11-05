package com.ato.aiproject.user.controller;

import com.ato.aiproject.core.dto.ApiResponse;
import com.ato.aiproject.user.dto.ChangePasswordRequestDto;
import com.ato.aiproject.user.dto.UpdateUserInfoCustomResponseDto;
import com.ato.aiproject.user.dto.UpdateUserInfoRequestDto;
import com.ato.aiproject.user.dto.UpdateUserInfoResponseDto;
import com.ato.aiproject.user.dto.UserInfoApiResponseDto;
import com.ato.aiproject.user.dto.UserInfoResponseDto;
import com.ato.aiproject.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * GET /api/users/me
     * 내 정보 조회
     */
    @GetMapping("/me")
    public ResponseEntity<UserInfoApiResponseDto> getUserInfo(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            UserInfoResponseDto userInfo = userService.getUserInfo(token);
            
            return ResponseEntity.ok(
                UserInfoApiResponseDto.success("회원 정보 조회 성공", userInfo)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                UserInfoApiResponseDto.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * PUT /api/users/me/password
     * 로그인한 사용자의 비밀번호 변경
     */
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ChangePasswordRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            userService.changePassword(token, dto.getCurrent_password(), dto.getNew_password());
            
            return ResponseEntity.ok(
                ApiResponse.success("비밀번호가 성공적으로 변경되었습니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * DELETE /api/users/me
     * 회원 탈퇴
     */
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            userService.deleteAccount(token);
            
            return ResponseEntity.ok(
                ApiResponse.success("회원 탈퇴가 정상적으로 처리되었습니다. 이용해주셔서 감사합니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * PUT /api/users/me
     * 회원 정보 수정
     */
    @PutMapping("/me")
    public ResponseEntity<UpdateUserInfoCustomResponseDto> updateUserInfo(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UpdateUserInfoRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            UpdateUserInfoResponseDto userInfo = userService.updateUserInfo(
                token, 
                dto.getNickname(), 
                dto.getBirth_date(), 
                dto.getSex()
            );
            
            // 커스텀 응답 생성
            UpdateUserInfoCustomResponseDto response = UpdateUserInfoCustomResponseDto.builder()
                    .success(true)
                    .result_code(200)
                    .message("회원 정보가 성공적으로 수정되었습니다.")
                    .updated_user_info(userInfo)
                    .build();
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            UpdateUserInfoCustomResponseDto errorResponse = UpdateUserInfoCustomResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .updated_user_info(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
