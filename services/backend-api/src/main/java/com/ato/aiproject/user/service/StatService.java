package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.ExerciseSet;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.entity.UserExercise;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.ExerciseSetRepository;
import com.ato.aiproject.core.repository.UserExerciseRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.ExerciseStatsItemDto;
import com.ato.aiproject.user.dto.ExerciseStatsResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatService {
    
    private final UserRepository userRepository;
    private final ExerciseSetRepository exerciseSetRepository;
    private final UserExerciseRepository userExerciseRepository;
    private final JwtUtil jwtUtil;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /**
     * 운동 통계 조회
     * @param token JWT 토큰
     * @param period 조회 기간 ("weekly" 또는 "monthly")
     * @param exerciseId 운동 ID (null이면 전체 운동)
     * @return 운동 통계
     */
    @Transactional(readOnly = true)
    public ExerciseStatsResponseDto getExerciseStats(String token, String period, Long exerciseId) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 기간 설정
        LocalDateTime startDate;
        if ("weekly".equalsIgnoreCase(period)) {
            // 최근 7일
            startDate = LocalDateTime.now().minusDays(6).withHour(0).withMinute(0).withSecond(0).withNano(0);
        } else if ("monthly".equalsIgnoreCase(period)) {
            // 최근 30일
            startDate = LocalDateTime.now().minusDays(29).withHour(0).withMinute(0).withSecond(0).withNano(0);
        } else {
            throw new RuntimeException("유효하지 않은 기간입니다. 'weekly' 또는 'monthly'를 입력해주세요.");
        }
        
        // 4. 운동 기록 조회
        List<ExerciseSet> exerciseSets;
        if (exerciseId != null) {
            // 특정 운동의 기록만 조회
            List<UserExercise> userExercises = userExerciseRepository.findByUserAndExercise_Id(user, exerciseId);
            if (userExercises.isEmpty()) {
                throw new RuntimeException("해당 운동을 찾을 수 없거나 접근 권한이 없습니다.");
            }
            
            List<Long> userExerciseIds = userExercises.stream()
                    .map(UserExercise::getId)
                    .collect(Collectors.toList());
            
            exerciseSets = exerciseSetRepository.findByUserExerciseIdInAndStartedAtAfterOrderByStartedAtAsc(
                    userExerciseIds, startDate);
        } else {
            // 전체 운동의 기록 조회
            List<UserExercise> allUserExercises = userExerciseRepository.findByUser(user);
            
            if (allUserExercises.isEmpty()) {
                // 운동 기록이 없으면 빈 데이터 반환
                return createEmptyStats(period, startDate);
            }
            
            List<Long> userExerciseIds = allUserExercises.stream()
                    .map(UserExercise::getId)
                    .collect(Collectors.toList());
            
            exerciseSets = exerciseSetRepository.findByUserExerciseIdInAndStartedAtAfterOrderByStartedAtAsc(
                    userExerciseIds, startDate);
        }
        
        // 5. 날짜별 통계 데이터 수집
        Map<LocalDate, List<BigDecimal>> dateAccuracyMap = new HashMap<>();
        Map<LocalDate, Integer> dateTotalCountMap = new HashMap<>();
        Map<LocalDate, Integer> dateTotalDurationMap = new HashMap<>();
        
        for (ExerciseSet exerciseSet : exerciseSets) {
            LocalDate date = exerciseSet.getStartedAt().toLocalDate();
            
            // 정확도 수집
            dateAccuracyMap.computeIfAbsent(date, k -> new ArrayList<>())
                    .add(exerciseSet.getAvgAccuracy());
            
            // 총 운동 횟수 수집
            dateTotalCountMap.put(date, 
                    dateTotalCountMap.getOrDefault(date, 0) + exerciseSet.getTotalCount());
            
            // 총 운동 시간 수집
            dateTotalDurationMap.put(date, 
                    dateTotalDurationMap.getOrDefault(date, 0) + exerciseSet.getTotalDurationSec());
        }
        
        // 6. 통계 데이터 생성
        List<ExerciseStatsItemDto> statsData = new ArrayList<>();
        LocalDate currentDate = startDate.toLocalDate();
        LocalDate endDate = LocalDate.now();
        
        while (!currentDate.isAfter(endDate)) {
            List<BigDecimal> accuracies = dateAccuracyMap.get(currentDate);
            BigDecimal avgAccuracy;
            
            if (accuracies != null && !accuracies.isEmpty()) {
                // 해당 날짜의 평균 정확도 계산
                BigDecimal sum = accuracies.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                avgAccuracy = sum.divide(
                        BigDecimal.valueOf(accuracies.size()), 
                        1, 
                        RoundingMode.HALF_UP
                );
            } else {
                // 기록이 없는 날은 0.0
                avgAccuracy = BigDecimal.ZERO;
            }
            
            statsData.add(ExerciseStatsItemDto.builder()
                    .date(currentDate.format(DATE_FORMATTER))
                    .avg_accuracy(avgAccuracy)
                    .total_count(dateTotalCountMap.getOrDefault(currentDate, 0))
                    .total_duration_sec(dateTotalDurationMap.getOrDefault(currentDate, 0))
                    .build());
            
            currentDate = currentDate.plusDays(1);
        }
        
        // 7. 응답 생성
        return ExerciseStatsResponseDto.builder()
                .type("정확도 필터")
                .period(period.toLowerCase())
                .stats_data(statsData)
                .build();
    }
    
    /**
     * 빈 통계 데이터 생성 (기록이 없는 경우)
     */
    private ExerciseStatsResponseDto createEmptyStats(String period, LocalDateTime startDate) {
        List<ExerciseStatsItemDto> statsData = new ArrayList<>();
        LocalDate currentDate = startDate.toLocalDate();
        LocalDate endDate = LocalDate.now();
        
        while (!currentDate.isAfter(endDate)) {
            statsData.add(ExerciseStatsItemDto.builder()
                    .date(currentDate.format(DATE_FORMATTER))
                    .avg_accuracy(BigDecimal.ZERO)
                    .total_count(0)
                    .total_duration_sec(0)
                    .build());
            
            currentDate = currentDate.plusDays(1);
        }
        
        return ExerciseStatsResponseDto.builder()
                .type("정확도 필터")
                .period(period.toLowerCase())
                .stats_data(statsData)
                .build();
    }
}
