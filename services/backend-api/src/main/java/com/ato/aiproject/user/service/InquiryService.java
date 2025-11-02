package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.Suggestion;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.SuggestionReplyRepository;
import com.ato.aiproject.core.repository.SuggestionRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.CreateInquiryResponseDto;
import com.ato.aiproject.user.dto.InquiriesResponseDto;
import com.ato.aiproject.user.dto.InquiryItemDto;
import com.ato.aiproject.user.dto.InquiryRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InquiryService {
    
    private final SuggestionRepository suggestionRepository;
    private final SuggestionReplyRepository suggestionReplyRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    
    private static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 나의 문의 내역 조회
     * @param token JWT 토큰
     * @param pageIndex 페이지 번호 (null이면 전체 조회)
     * @return 문의 목록
     */
    @Transactional(readOnly = true)
    public InquiriesResponseDto getMyInquiries(String token, Integer pageIndex) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 문의 목록 조회
        List<Suggestion> suggestions;
        if (pageIndex == null) {
            // 전체 조회
            suggestions = suggestionRepository.findByUserOrderByCreatedAtDesc(user);
        } else {
            // 페이징 조회
            Pageable pageable = PageRequest.of(pageIndex, PAGE_SIZE);
            Page<Suggestion> page = suggestionRepository.findByUserOrderByCreatedAtDesc(user, pageable);
            suggestions = page.getContent();
        }
        
        // 4. DTO 변환
        List<InquiryItemDto> inquiryItems = suggestions.stream()
                .map(this::convertToInquiryItemDto)
                .collect(Collectors.toList());
        
        // 5. 응답 생성
        return InquiriesResponseDto.builder()
                .inquiries(inquiryItems)
                .build();
    }
    
    /**
     * Suggestion 엔티티를 InquiryItemDto로 변환
     */
    private InquiryItemDto convertToInquiryItemDto(Suggestion suggestion) {
        // 답변 존재 여부 확인
        boolean hasReply = suggestionReplyRepository.findBySuggestion(suggestion).isPresent();
        
        return InquiryItemDto.builder()
                .inquiry_id(suggestion.getId())
                .category(suggestion.getCategory().name())
                .title(suggestion.getTitle())
                .status(hasReply ? "답변 완료" : "처리중")
                .created_at(suggestion.getCreatedAt().format(DATE_FORMATTER))
                .build();
    }
    
    /**
     * 문의 작성
     * @param token JWT 토큰
     * @param dto 문의 작성 요청 데이터
     * @return 생성된 문의 ID
     */
    @Transactional
    public CreateInquiryResponseDto createInquiry(String token, InquiryRequestDto dto) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 카테고리 유효성 검증
        Suggestion.SuggestionCategory category;
        try {
            category = Suggestion.SuggestionCategory.valueOf(dto.getCategory().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("유효하지 않은 카테고리입니다. (QNA, REPORT, FEEDBACK 중 하나를 입력하세요)");
        }
        
        // 4. 문의 생성
        Suggestion suggestion = Suggestion.builder()
                .user(user)
                .category(category)
                .title(dto.getTitle())
                .content(dto.getContent())
                .build();
        
        // 5. 저장
        Suggestion savedSuggestion = suggestionRepository.save(suggestion);
        
        // 6. 응답 생성
        return CreateInquiryResponseDto.builder()
                .inquiry_id(savedSuggestion.getId())
                .build();
    }
}
