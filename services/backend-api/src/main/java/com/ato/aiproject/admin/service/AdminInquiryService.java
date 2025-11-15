package com.ato.aiproject.admin.service;

import com.ato.aiproject.admin.dto.AdminInquiriesResponseDto;
import com.ato.aiproject.admin.dto.AdminInquiryDetailDto;
import com.ato.aiproject.admin.dto.AdminInquiryItemDto;
import com.ato.aiproject.admin.dto.ReplyInquiryResponseDto;
import com.ato.aiproject.core.entity.Admin;
import com.ato.aiproject.core.entity.EditLog;
import com.ato.aiproject.core.entity.Suggestion;
import com.ato.aiproject.core.entity.SuggestionReply;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AdminRepository;
import com.ato.aiproject.core.repository.EditLogRepository;
import com.ato.aiproject.core.repository.SuggestionReplyRepository;
import com.ato.aiproject.core.repository.SuggestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminInquiryService {
    
    private final SuggestionRepository suggestionRepository;
    private final SuggestionReplyRepository suggestionReplyRepository;
    private final AdminRepository adminRepository;
    private final EditLogRepository editLogRepository;
    private final JwtUtil jwtUtil;
    
    private static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 관리자용 문의 내역 조회 (검색 및 필터링 지원)
     * @param token 관리자 JWT 토큰
     * @param pageIndex 페이지 번호 (null이면 전체 조회)
     * @param keyword 검색 키워드 (제목/내용 검색)
     * @param inquiryStatus 문의 상태 (등록/미등록/전체)
     * @param searchType 검색 유형 (추후 확장용)
     * @return 문의 목록
     */
    @Transactional(readOnly = true)
    public AdminInquiriesResponseDto getInquiries(String token, Integer pageIndex, String keyword, 
                                                    String inquiryStatus, String searchType) {
        // 1. JWT 토큰에서 관리자 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 관리자 확인
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));
        
        // 3. 페이징 설정
        Page<Suggestion> page;
        if (pageIndex == null) {
            // 전체 조회 (페이징 없음 - 첫 1000개만)
            pageIndex = 0;
            Pageable pageable = PageRequest.of(pageIndex, 1000);
            page = getSuggestionsPage(pageable, keyword, inquiryStatus);
        } else {
            // 페이징 조회
            Pageable pageable = PageRequest.of(pageIndex, PAGE_SIZE);
            page = getSuggestionsPage(pageable, keyword, inquiryStatus);
        }
        
        List<Suggestion> suggestions = page.getContent();
        
        // 4. 문의 상태 필터링 (답변 여부)
        if (inquiryStatus != null && !inquiryStatus.isEmpty()) {
            suggestions = filterByInquiryStatus(suggestions, inquiryStatus);
        }
        
        // 5. DTO 변환
        List<AdminInquiryItemDto> inquiryItems = suggestions.stream()
                .map(this::convertToAdminInquiryItemDto)
                .collect(Collectors.toList());
        
        // 6. 응답 생성
        return AdminInquiriesResponseDto.builder()
                .inquiries(inquiryItems)
                .build();
    }
    
    /**
     * 조건에 맞는 문의 페이지 조회
     */
    private Page<Suggestion> getSuggestionsPage(Pageable pageable, String keyword, String inquiryStatus) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 키워드 검색
            return suggestionRepository.searchByKeyword(keyword.trim(), pageable);
        } else {
            // 전체 조회
            return suggestionRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
    }
    
    /**
     * 문의 상태로 필터링
     */
    private List<Suggestion> filterByInquiryStatus(List<Suggestion> suggestions, String inquiryStatus) {
        switch (inquiryStatus.toLowerCase()) {
            case "완료":
            case "등록":
                // 답변이 있는 문의 (COMPLETED)
                return suggestions.stream()
                        .filter(s -> suggestionReplyRepository.findBySuggestion(s).isPresent())
                        .collect(Collectors.toList());
            case "대기중":
            case "미등록":
                // 답변이 없고 1시간 미만인 문의 (PENDING)
                return suggestions.stream()
                        .filter(s -> suggestionReplyRepository.findBySuggestion(s).isEmpty())
                        .filter(s -> {
                            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
                            return s.getCreatedAt().isAfter(oneHourAgo);
                        })
                        .collect(Collectors.toList());
            case "처리중":
                // 답변이 없고 1시간 이상 경과한 문의 (IN_PROGRESS)
                return suggestions.stream()
                        .filter(s -> suggestionReplyRepository.findBySuggestion(s).isEmpty())
                        .filter(s -> {
                            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
                            return s.getCreatedAt().isBefore(oneHourAgo) || s.getCreatedAt().isEqual(oneHourAgo);
                        })
                        .collect(Collectors.toList());
            case "전체":
            default:
                return suggestions;
        }
    }
    
    /**
     * Suggestion 엔티티를 AdminInquiryItemDto로 변환
     */
    private AdminInquiryItemDto convertToAdminInquiryItemDto(Suggestion suggestion) {
        // 문의 상태 계산
        String status = calculateInquiryStatus(suggestion);
        
        return AdminInquiryItemDto.builder()
                .inquiry_id(suggestion.getId())
                .category(suggestion.getCategory().name())
                .title(suggestion.getTitle())
                .user_nickname(suggestion.getUser().getNickname())
                .created_at(suggestion.getCreatedAt().format(DATE_FORMATTER))
                .status(status)
                .build();
    }
    
    /**
     * 문의 상태 계산
     * @param suggestion 문의
     * @return PENDING(대기중), IN_PROGRESS(처리중), COMPLETED(완료)
     */
    private String calculateInquiryStatus(Suggestion suggestion) {
        // 답변이 있으면 완료
        Optional<SuggestionReply> reply = suggestionReplyRepository.findBySuggestion(suggestion);
        if (reply.isPresent()) {
            return "COMPLETED";
        }
        
        // 답변이 없으면 생성 시간으로 판단
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        if (suggestion.getCreatedAt().isAfter(oneHourAgo)) {
            return "PENDING";  // 1시간 미만: 대기중
        } else {
            return "IN_PROGRESS";  // 1시간 이상: 처리중
        }
    }
    
    /**
     * 문의 상세 정보 조회
     * @param token 관리자 JWT 토큰
     * @param inquiryId 문의 ID
     * @return 문의 상세 정보
     */
    @Transactional(readOnly = true)
    public AdminInquiryDetailDto getInquiryDetail(String token, Long inquiryId) {
        // 1. JWT 토큰에서 관리자 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 관리자 확인
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));
        
        // 3. 문의 조회
        Suggestion suggestion = suggestionRepository.findById(inquiryId)
                .orElseThrow(() -> new RuntimeException("문의를 찾을 수 없습니다"));
        
        // 4. 답변 조회
        Optional<SuggestionReply> replyOptional = suggestionReplyRepository.findBySuggestion(suggestion);
        
        // 5. DTO 변환
        return convertToAdminInquiryDetailDto(suggestion, replyOptional.orElse(null));
    }
    
    /**
     * Suggestion 엔티티를 AdminInquiryDetailDto로 변환
     */
    private AdminInquiryDetailDto convertToAdminInquiryDetailDto(Suggestion suggestion, SuggestionReply reply) {
        // 사용자 정보
        AdminInquiryDetailDto.UserInfoDto userInfo = AdminInquiryDetailDto.UserInfoDto.builder()
                .user_id(suggestion.getUser().getId())
                .nickname(suggestion.getUser().getNickname())
                .build();
        
        // 답변 정보 (있는 경우만)
        AdminInquiryDetailDto.RepliesDetailDto repliesDetail = null;
        if (reply != null) {
            AdminInquiryDetailDto.AdminInfoDto adminInfo = AdminInquiryDetailDto.AdminInfoDto.builder()
                    .admin_name(reply.getAdmin().getName())
                    .replied_content(reply.getContent())
                    .replied_at(reply.getCreatedAt().format(DATE_FORMATTER))
                    .build();
            
            repliesDetail = AdminInquiryDetailDto.RepliesDetailDto.builder()
                    .reply_id(reply.getId())
                    .admin_info(adminInfo)
                    .build();
        }
        
        // 문의 상태 계산
        String status = calculateInquiryStatus(suggestion);
        
        // 문의 상세 정보
        return AdminInquiryDetailDto.builder()
                .inquiry_id(suggestion.getId())
                .user_info(userInfo)
                .category(suggestion.getCategory().name())
                .title(suggestion.getTitle())
                .content(suggestion.getContent())
                .created_at(suggestion.getCreatedAt().format(DATE_FORMATTER))
                .status(status)
                .replies_detail(repliesDetail)
                .build();
    }
    
    /**
     * 문의에 답변 등록
     * @param token 관리자 JWT 토큰
     * @param inquiryId 문의 ID
     * @param repliedContent 답변 내용
     * @return 등록된 답변 정보
     */
    @Transactional
    public ReplyInquiryResponseDto replyToInquiry(String token, Long inquiryId, String repliedContent) {
        // 1. JWT 토큰에서 관리자 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 관리자 조회
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));
        
        // 3. 문의 조회
        Suggestion suggestion = suggestionRepository.findById(inquiryId)
                .orElseThrow(() -> new RuntimeException("문의를 찾을 수 없습니다"));
        
        // 4. 이미 답변이 있는지 확인
        Optional<SuggestionReply> existingReply = suggestionReplyRepository.findBySuggestion(suggestion);
        if (existingReply.isPresent()) {
            throw new RuntimeException("이미 답변이 등록된 문의입니다");
        }
        
        // 5. 답변 생성
        SuggestionReply reply = SuggestionReply.builder()
                .suggestion(suggestion)
                .admin(admin)
                .content(repliedContent)
                .build();
        
        // 6. 저장
        suggestionReplyRepository.save(reply);
        
        // 7. 로그 기록
        saveEditLog(admin.getId(), EditLog.ActionType.INSERT, "SUGGESTION_REPLIES", reply.getId(), 
                   "CONTENT","", repliedContent, "문의 답변 등록: 문의 ID " + inquiryId);
        
        // 8. 응답 생성
        ReplyInquiryResponseDto.ReplyInfoDto replyInfo = ReplyInquiryResponseDto.ReplyInfoDto.builder()
                .inquiry_id(inquiryId)
                .admin_name(admin.getName())
                .replied_content(repliedContent)
                .build();
        
        return ReplyInquiryResponseDto.builder()
                .reply_info(replyInfo)
                .build();
    }

    /**
     * 수정 로그 저장
     */
    private void saveEditLog(Long adminId, EditLog.ActionType action, String tableName, 
                            Long targetId, String column, String beforeValue, String afterValue, String description) {
        EditLog log = EditLog.builder()
                .editorType(EditLog.EditorType.ADMIN)
                .editorId(adminId)
                .action(action)
                .editedTable(tableName)
                .editedId(targetId)
                .editedColumn(column)
                .beforeValue(beforeValue)
                .afterValue(afterValue)
                .editedAt(LocalDateTime.now())
                .description(description)
                .build();
        
        editLogRepository.save(log);
    }
}
