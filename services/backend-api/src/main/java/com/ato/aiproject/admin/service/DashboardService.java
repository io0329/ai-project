package com.ato.aiproject.admin.service;

import com.ato.aiproject.admin.dto.DashboardResponseDto;
import com.ato.aiproject.core.entity.Suggestion;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AdminRepository;
import com.ato.aiproject.core.repository.ExerciseRepository;
import com.ato.aiproject.core.repository.SuggestionReplyRepository;
import com.ato.aiproject.core.repository.SuggestionRepository;
import com.ato.aiproject.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final SuggestionRepository suggestionRepository;
    private final SuggestionReplyRepository suggestionReplyRepository;
    private final AdminRepository adminRepository;
    private final JwtUtil jwtUtil;
    
    /**
     * 대시보드 요약 정보 조회
     * @param token 관리자 JWT 토큰
     * @return 대시보드 데이터
     */
    @Transactional(readOnly = true)
    public DashboardResponseDto getDashboardData(String token) {
        // 1. JWT 토큰에서 관리자 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 관리자 확인
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));
        
        // 3. 전체 사용자 수 조회
        long totalUsers = userRepository.count();
        
        // 4. 오늘 신규 가입자 수 조회
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        long newSignupsToday = userRepository.countByCreatedAtBetween(todayStart, todayEnd);
        
        // 5. 미처리 문의 수 조회 (답변이 없는 문의)
        List<Suggestion> allSuggestions = suggestionRepository.findAll();
        long pendingInquiries = allSuggestions.stream()
                .filter(suggestion -> suggestionReplyRepository.findBySuggestion(suggestion).isEmpty())
                .count();
        
        // 6. 제공 중인 운동 종류 수 조회
        long totalExercises = exerciseRepository.count();
        
        // 7. 응답 생성
        return DashboardResponseDto.builder()
                .total_users((int) totalUsers)
                .new_signups_today((int) newSignupsToday)
                .pending_inquiries((int) pendingInquiries)
                .total_exercises_served((int) totalExercises)
                .build();
    }
}
