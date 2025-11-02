package com.ato.aiproject.admin.controller;

import com.ato.aiproject.admin.dto.AdminInquiriesResponseDto;
import com.ato.aiproject.admin.dto.AdminInquiryDetailDto;
import com.ato.aiproject.admin.dto.AdminInquiryDetailResponseDto;
import com.ato.aiproject.admin.dto.ReplyInquiryRequestDto;
import com.ato.aiproject.admin.dto.ReplyInquiryResponseDto;
import com.ato.aiproject.admin.service.AdminInquiryService;
import com.ato.aiproject.core.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminInquiryController {
    
    private final AdminInquiryService adminInquiryService;
    
    /**
     * GET /api/admin/inquiries
     * 관리자용 문의 내역 조회 (검색 및 필터링 지원)
     */
    @GetMapping("/inquiries")
    public ResponseEntity<ApiResponse<AdminInquiriesResponseDto>> getInquiries(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "inquiry_status", required = false) String inquiryStatus,
            @RequestParam(value = "search_type", required = false) String searchType) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            // page 파라미터 처리 (1부터 시작하는 페이지를 0부터 시작하도록 변환)
            Integer pageIndex = null;
            if (page != null) {
                pageIndex = page < 1 ? 0 : page - 1;
            }
            
            AdminInquiriesResponseDto response = adminInquiryService.getInquiries(
                    token, pageIndex, keyword, inquiryStatus, searchType);
            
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
     * GET /api/admin/inquiries/{inquiryId}
     * 특정 문의 상세 정보 조회
     */
    @GetMapping("/inquiries/{inquiryId}")
    public ResponseEntity<AdminInquiryDetailResponseDto> getInquiryDetail(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long inquiryId) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            AdminInquiryDetailDto detail = adminInquiryService.getInquiryDetail(token, inquiryId);
            
            return ResponseEntity.ok(
                AdminInquiryDetailResponseDto.success("문의 상세 정보 조회 성공", detail)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                AdminInquiryDetailResponseDto.error(400, e.getMessage())
            );
        }
    }
    
    /**
     * PUT /api/admin/inquiries/{inquiryId}
     * 문의에 답변 등록
     */
    @PutMapping("/inquiries/{inquiryId}")
    public ResponseEntity<ApiResponse<ReplyInquiryResponseDto>> replyToInquiry(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long inquiryId,
            @Valid @RequestBody ReplyInquiryRequestDto dto) {
        try {
            // Bearer 토큰에서 실제 토큰 추출
            String token = authHeader.replace("Bearer ", "");
            
            ReplyInquiryResponseDto response = adminInquiryService.replyToInquiry(
                    token, inquiryId, dto.getReplied_content());
            
            return ResponseEntity.ok(
                ApiResponse.success("문의에 대한 답변이 성공적으로 등록되었습니다.", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(400, e.getMessage())
            );
        }
    }
}
