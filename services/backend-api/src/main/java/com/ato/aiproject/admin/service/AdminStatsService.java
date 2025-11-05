package com.ato.aiproject.admin.service;

import com.ato.aiproject.admin.dto.ExerciseSelectionStatsDto;
import com.ato.aiproject.core.entity.ExerciseSet;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AdminRepository;
import com.ato.aiproject.core.repository.ExerciseSetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminStatsService {
    
    private final AdminRepository adminRepository;
    private final ExerciseSetRepository exerciseSetRepository;
    private final JwtUtil jwtUtil;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /**
     * 운동 선택 통계 조회
     * @param token JWT 토큰 (관리자)
     * @param startDate 시작일 (Optional, 기본값: 이번 달 1일)
     * @param endDate 종료일 (Optional, 기본값: 오늘)
     * @return 운동별 선택 횟수 통계
     */
    @Transactional(readOnly = true)
    public ExerciseSelectionStatsResult getExerciseSelectionStats(String token, String startDate, String endDate) {
        // 1. JWT 토큰 검증 및 관리자 확인
        String loginId = jwtUtil.getLoginIdFromToken(token);
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자 권한이 필요합니다"));
        
        // 2. 날짜 범위 설정
        LocalDate start;
        LocalDate end;
        
        if (startDate == null && endDate == null) {
            // 둘 다 없으면 이번 달
            LocalDate today = LocalDate.now();
            start = today.withDayOfMonth(1);
            end = today;
        } else if (startDate != null && endDate != null) {
            // 둘 다 있으면 해당 기간
            start = LocalDate.parse(startDate, DATE_FORMATTER);
            end = LocalDate.parse(endDate, DATE_FORMATTER);
        } else {
            throw new RuntimeException("start_date와 end_date는 둘 다 제공하거나 둘 다 생략해야 합니다");
        }
        
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.plusDays(1).atStartOfDay();
        
        // 3. 해당 기간의 모든 운동 기록 조회
        List<ExerciseSet> allSets = exerciseSetRepository.findAll().stream()
                .filter(set -> !set.getStartedAt().isBefore(startDateTime) && set.getStartedAt().isBefore(endDateTime))
                .collect(Collectors.toList());
        
        // 4. 운동별로 그룹화하여 카운트
        Map<Long, Long> exerciseCountMap = allSets.stream()
                .collect(Collectors.groupingBy(
                        set -> set.getUserExercise().getExercise().getId(),
                        Collectors.counting()
                ));
        
        // 5. DTO로 변환
        List<ExerciseSelectionStatsDto> stats = exerciseCountMap.entrySet().stream()
                .map(entry -> {
                    // 운동 정보 가져오기
                    ExerciseSet sampleSet = allSets.stream()
                            .filter(set -> set.getUserExercise().getExercise().getId().equals(entry.getKey()))
                            .findFirst()
                            .orElseThrow();
                    
                    return ExerciseSelectionStatsDto.builder()
                            .exercise_id(entry.getKey())
                            .exercise_name(sampleSet.getUserExercise().getExercise().getName())
                            .selection_count(entry.getValue().intValue())
                            .build();
                })
                .sorted((a, b) -> b.getSelection_count().compareTo(a.getSelection_count()))  // 많이 선택된 순
                .collect(Collectors.toList());
        
        // 6. 기간 문자열 생성
        String periodString = start.format(DATE_FORMATTER) + " ~ " + end.format(DATE_FORMATTER);
        
        return new ExerciseSelectionStatsResult(periodString, stats);
    }
    
    /**
     * 운동 선택 통계 결과 wrapper
     */
    public static class ExerciseSelectionStatsResult {
        private final String period;
        private final List<ExerciseSelectionStatsDto> stats;
        
        public ExerciseSelectionStatsResult(String period, List<ExerciseSelectionStatsDto> stats) {
            this.period = period;
            this.stats = stats;
        }
        
        public String getPeriod() {
            return period;
        }
        
        public List<ExerciseSelectionStatsDto> getStats() {
            return stats;
        }
    }
}


