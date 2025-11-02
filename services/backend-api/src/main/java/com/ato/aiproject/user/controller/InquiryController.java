package com.ato.aiproject.user.controller;

import com.ato.aiproject.core.dto.ApiResponse;
import com.ato.aiproject.user.dto.CreateInquiryResponseDto;
import com.ato.aiproject.user.dto.InquiriesResponseDto;
import com.ato.aiproject.user.dto.InquiryRequestDto;
import com.ato.aiproject.user.service.InquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class InquiryController {
    
    private final InquiryService inquiryService;
    
    /**
     * GET /api/users/me/inquiries
     * 나의 문의 내역 조회
     */
    @GetMapping("/inquiries")
    public ResponseEntity<ApiResponse<InquiriesResponseDto>> getMyInquiries(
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
            
            InquiriesResponseDto response = inquiryService.getMyInquiries(token, pageIndex);
            
            return ResponseEntity.ok(
                ApiResponse.success("문의 내역 조회 성공", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * POST /api/users/me/inquiries
     * 문의 작성
     */
    @PostMapping("/inquiries")
    public ResponseEntity<ApiResponse<CreateInquiryResponseDto>> createInquiry(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody InquiryRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            CreateInquiryResponseDto response = inquiryService.createInquiry(token, dto);
            
            return ResponseEntity.ok(
                ApiResponse.success("문의가 성공적으로 접수되었습니다.", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
