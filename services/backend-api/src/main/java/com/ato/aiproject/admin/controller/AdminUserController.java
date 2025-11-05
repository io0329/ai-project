package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.AdminCreateUserRequestDto;
import com.ato.aiproject.admin.dto.AdminCreateUserResponseDto;
import com.ato.aiproject.admin.dto.AdminUpdateUserRequestDto;
import com.ato.aiproject.admin.dto.AdminUpdateUserResponseDto;
import com.ato.aiproject.admin.dto.AdminUserDetailDto;
import com.ato.aiproject.admin.dto.AdminUsersResponseDto;
import com.ato.aiproject.admin.dto.NewUserInfoDto;
import com.ato.aiproject.admin.service.AdminUserService;
import com.ato.aiproject.core.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    
    private final AdminUserService adminUserService;
    
    /**
     * POST /api/admin/users
     * 신규 사용자 추가
     */
    @PostMapping
    public ResponseEntity<AdminCreateUserResponseDto> createUser(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody AdminCreateUserRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            NewUserInfoDto data = adminUserService.createUser(token, dto);
            
            AdminCreateUserResponseDto response = AdminCreateUserResponseDto.builder()
                    .success(true)
                    .result_code(201)
                    .message("사용자 계정이 성공적으로 생성되었습니다.")
                    .data(data)
                    .build();
            
            return ResponseEntity.status(201).body(response);
        } catch (Exception e) {
            AdminCreateUserResponseDto errorResponse = AdminCreateUserResponseDto.builder()
                    .success(false)
                    .result_code(400)
                    .message(e.getMessage())
                    .data(null)
                    .build();
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * GET /api/admin/users
     * 전체 사용자 목록 조회
     */
    @GetMapping
    public ResponseEntity<ApiResponse<AdminUsersResponseDto>> getAllUsers(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // page 파라미터 처리 (1부터 시작하는 페이지를 0부터 시작하도록 변환)
            Integer pageIndex = null;
            if (page != null) {
                pageIndex = page < 1 ? 0 : page - 1;
            }
            
            AdminUsersResponseDto response = adminUserService.getAllUsers(token, pageIndex);
            
            return ResponseEntity.ok(
                ApiResponse.success("사용자 목록 조회 성공", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * GET /api/admin/users/{userId}
     * 특정 사용자 상세 정보 조회
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<AdminUserDetailDto>> getUserDetail(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("userId") Long userId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            AdminUserDetailDto response = adminUserService.getUserDetail(token, userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("사용자 상세 정보 조회 성공", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * PUT /api/admin/users/{userId}
     * 사용자 정보 수정
     */
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<AdminUpdateUserResponseDto>> updateUser(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("userId") Long userId,
            @RequestBody AdminUpdateUserRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            AdminUpdateUserResponseDto response = adminUserService.updateUser(token, userId, dto);
            
            return ResponseEntity.ok(
                ApiResponse.success("사용자 정보가 성공적으로 수정되었습니다.", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * DELETE /api/admin/users/{userId}
     * 사용자 계정 삭제
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("userId") Long userId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            adminUserService.deleteUser(token, userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("사용자 계정이 성공적으로 삭제되었습니다.")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
