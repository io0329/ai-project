package com.ato.aiproject.user.controller;

import com.ato.aiproject.core.dto.ApiResponse;
import com.ato.aiproject.user.dto.MileageLedgerResponseDto;
import com.ato.aiproject.user.dto.MileageResponseDto;
import com.ato.aiproject.user.dto.MileageShopResponseDto;
import com.ato.aiproject.user.dto.SpendMileageRequestDto;
import com.ato.aiproject.user.dto.SpendMileageResponseDto;
import com.ato.aiproject.user.service.MileageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class MileageController {
    
    private final MileageService mileageService;
    
    /**
     * GET /api/users/me/mileage
     * 마일리지 잔액 조회
     */
    @GetMapping("/mileage")
    public ResponseEntity<ApiResponse<MileageResponseDto>> getMileage(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            MileageResponseDto response = mileageService.getMileageBalance(token);
            
            return ResponseEntity.ok(
                ApiResponse.success("마일리지 내역 요청 수신", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * GET /api/users/me/mileage_ledger
     * 마일리지 내역 조회 (페이징 선택)
     */
    @GetMapping("/mileage_ledger")
    public ResponseEntity<ApiResponse<MileageLedgerResponseDto>> getMileageLedger(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // page가 null이면 전체 조회, 있으면 해당 페이지 조회
            Integer pageIndex = null;
            if (page != null) {
                // 페이지는 0부터 시작하지만 사용자 입력은 1부터 시작할 수 있으므로 처리
                pageIndex = page < 1 ? 0 : page - 1;
            }
            
            MileageLedgerResponseDto response = mileageService.getMileageLedger(token, pageIndex);
            
            return ResponseEntity.ok(
                ApiResponse.success("마일리지 내역 조회 성공", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * GET /api/users/me/mileage_shop
     * 마일리지 상점 조회 (페이징 선택)
     */
    @GetMapping("/mileage_shop")
    public ResponseEntity<ApiResponse<MileageShopResponseDto>> getMileageShop(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // page가 null이면 전체 조회, 있으면 해당 페이지 조회
            Integer pageIndex = null;
            if (page != null) {
                // 페이지는 0부터 시작하지만 사용자 입력은 1부터 시작할 수 있으므로 처리
                pageIndex = page < 1 ? 0 : page - 1;
            }
            
            MileageShopResponseDto response = mileageService.getMileageShop(token, pageIndex);
            
            return ResponseEntity.ok(
                ApiResponse.success("마일리지 상점 조회 성공", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * POST /api/users/me/mileage/spend
     * 마일리지 사용 (운동 구매/해금)
     */
    @PostMapping("/mileage/spend")
    public ResponseEntity<ApiResponse<SpendMileageResponseDto>> spendMileage(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody SpendMileageRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            MileageService.SpendMileageResult result = mileageService.spendMileage(token, dto.getUser_exercise_id());
            
            // 동적 메시지 생성
            String message = String.format("'%s' 운동이 성공적으로 구매되었습니다.", result.getExerciseName());
            
            return ResponseEntity.ok(
                ApiResponse.success(message, result.getResponse())
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
