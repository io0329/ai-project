package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.Exercise;
import com.ato.aiproject.core.entity.ExerciseSet;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.ExerciseSetRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.core.entity.UserExercise;
import com.ato.aiproject.core.repository.UserExerciseRepository;
import com.ato.aiproject.core.repository.ExerciseRepository;
import com.ato.aiproject.user.dto.*;
import com.ato.aiproject.user.dto.ExerciseItemDto;
import com.ato.aiproject.user.dto.ExerciseRecordItemDto;
import com.ato.aiproject.user.dto.ExerciseRecordsResponseDto;
import com.ato.aiproject.user.dto.ExerciseStatsItemDto;
import com.ato.aiproject.user.dto.ExerciseStatsResponseDto;
import com.ato.aiproject.user.dto.ExercisesResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExerciseService {
    
    private final UserRepository userRepository;
    private final ExerciseSetRepository exerciseSetRepository;
    private final UserExerciseRepository userExerciseRepository;
    private final ExerciseRepository exerciseRepository;
    private final JwtUtil jwtUtil;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /**
     * 운동 기록 목록 조회
     * @param token JWT 토큰
     * @param page 페이지 번호 (Optional, null이면 전체 조회)
     * @param exerciseId 운동 ID (Optional, null이면 전체 운동)
     * @return 운동 기록 목록
     */
    @Transactional(readOnly = true)
    public ExerciseRecordsResponseDto getExerciseRecords(String token, Integer page, Long exerciseId) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 운동 기록 조회
        List<ExerciseSet> exerciseSets;
        int totalPages = 0;
        
        if (exerciseId != null) {
            // 특정 운동의 기록만 조회
            if (page == null) {
                exerciseSets = exerciseSetRepository.findByUserAndExerciseOrderByStartedAtDesc(user, exerciseId);
            } else {
                Pageable pageable = PageRequest.of(page, 20);
                Page<ExerciseSet> exercisePage = exerciseSetRepository.findByUserAndExerciseOrderByStartedAtDesc(user, exerciseId, pageable);
                exerciseSets = exercisePage.getContent();
                totalPages = exercisePage.getTotalPages();
            }
        } else {
            // 전체 운동 기록 조회
            if (page == null) {
                exerciseSets = exerciseSetRepository.findByUserOrderByStartedAtDesc(user);
            } else {
                Pageable pageable = PageRequest.of(page, 20);
                Page<ExerciseSet> exercisePage = exerciseSetRepository.findByUserOrderByStartedAtDesc(user, pageable);
                exerciseSets = exercisePage.getContent();
                totalPages = exercisePage.getTotalPages();
            }
        }
        
        // 4. DTO 변환
        List<ExerciseRecordItemDto> recordItems = exerciseSets.stream()
                .map(exerciseSet -> {
                    Exercise exercise = exerciseSet.getUserExercise().getExercise();
                    return ExerciseRecordItemDto.builder()
                            .record_id(exerciseSet.getId())
                            .exercise_name(exercise.getName())
                            .exercise_category(convertCategoryToKorean(exercise.getCategory()))
                            .started_at(exerciseSet.getStartedAt().format(DATE_TIME_FORMATTER))
                            .total_duration_sec(exerciseSet.getTotalDurationSec())
                            .total_count(exerciseSet.getTotalCount())
                            .avg_accuracy(exerciseSet.getAvgAccuracy())
                            .build();
                })
                .collect(Collectors.toList());
        
        // 5. 응답 생성
        return ExerciseRecordsResponseDto.builder()
                .total_pages(totalPages)
                .records(recordItems)
                .build();
    }
    
    /**
     * 기간별 운동 통계 조회
     * @param token JWT 토큰
     * @param period 조회 기간 ("weekly" 또는 "monthly")
     * @param exerciseId 운동 ID (Optional, null이면 전체 운동)
     * @return 기간별 운동 기록 목록
     */
    @Transactional(readOnly = true)
    public ExerciseStatsResponseDto getExerciseStats(String token, String period, Long exerciseId) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. period 검증
        if (!period.equals("weekly") && !period.equals("monthly")) {
            throw new RuntimeException("period는 'weekly' 또는 'monthly'만 가능합니다");
        }
        
        // 4. 기간 계산
        LocalDate now = LocalDate.now();
        LocalDate startDate;
        
        if (period.equals("weekly")) {
            // 최근 7일
            startDate = now.minusDays(6); // 오늘 포함 7일
        } else {
            // 최근 30일
            startDate = now.minusDays(29); // 오늘 포함 30일
        }
        
        // 5. 사용자의 운동 기록 조회 (기간 필터링)
        List<ExerciseSet> exerciseSets;
        if (exerciseId != null) {
            // 특정 운동만 조회
            UserExercise userExercise = userExerciseRepository.findByUserAndExerciseId(user, exerciseId)
                    .orElseThrow(() -> new RuntimeException("사용자가 소유하지 않거나 존재하지 않는 운동입니다"));
            exerciseSets = exerciseSetRepository.findByUserExerciseAndStartedAtAfterOrderByStartedAtAsc(
                    userExercise, startDate.atStartOfDay());
        } else {
            // 전체 운동 조회
            List<UserExercise> userExercises = userExerciseRepository.findByUser(user);
            List<Long> userExerciseIds = userExercises.stream()
                    .map(UserExercise::getId)
                    .collect(Collectors.toList());
            
            if (userExerciseIds.isEmpty()) {
                return ExerciseStatsResponseDto.builder()
                        .type("정확도 필터")
                        .period(period)
                        .stats_data(new ArrayList<>())
                        .build();
            }
            
            exerciseSets = exerciseSetRepository.findByUserExerciseIdInAndStartedAtAfterOrderByStartedAtAsc(
                    userExerciseIds, startDate.atStartOfDay());
        }
        
        // 6. DTO 변환 (평균 계산 없이 그대로)
        List<ExerciseStatsItemDto> statsData = exerciseSets.stream()
                .map(set -> ExerciseStatsItemDto.builder()
                        .date(set.getStartedAt().format(DATE_TIME_FORMATTER))
                        .avg_accuracy(set.getAvgAccuracy())
                        .build())
                .collect(Collectors.toList());
        
        // 7. 응답 생성
        return ExerciseStatsResponseDto.builder()
                .type("정확도 필터")
                .period(period)
                .stats_data(statsData)
                .build();
    }
    
    /**
     * 운동 목록 조회
     * @param token JWT 토큰
     * @param category 운동 카테고리 (Optional, null이면 전체)
     * @return 운동 목록
     */
    @Transactional(readOnly = true)
    public ExercisesResponseDto getExercises(String token, String category) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 카테고리별 운동 조회
        List<Exercise> exercises;
        if (category != null && !category.isEmpty()) {
            // 카테고리 검증 및 변환
            Exercise.ExerciseCategory exerciseCategory;
            try {
                exerciseCategory = Exercise.ExerciseCategory.valueOf(category.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("유효하지 않은 카테고리입니다. STAND, SIT, LIE 중 하나를 입력하세요.");
            }
            exercises = exerciseRepository.findByCategory(exerciseCategory);
        } else {
            // 전체 운동 조회
            exercises = exerciseRepository.findAll();
        }
        
        // 4. 사용자의 소유 운동 조회
        List<UserExercise> userExercises = userExerciseRepository.findByUser(user);
        Map<Long, UserExercise> userExerciseMap = userExercises.stream()
                .collect(Collectors.toMap(
                        ue -> ue.getExercise().getId(),
                        ue -> ue
                ));
        
        // 5. DTO 변환
        List<ExerciseItemDto> exerciseItems = exercises.stream()
                .map(exercise -> {
                    UserExercise userExercise = userExerciseMap.get(exercise.getId());
                    boolean isUnlocked = userExercise != null && userExercise.getUnlockedAt() != null;
                    
                    return ExerciseItemDto.builder()
                            .user_exercise_id(userExercise != null ? userExercise.getId() : null)
                            .category(convertCategoryToKorean(exercise.getCategory()))
                            .exercise(exercise.getName())  // name -> exercise로 변경
                            .is_unlocked(isUnlocked)
                            .build();
                })
                .collect(Collectors.toList());
        
        // 6. 응답 생성
        return ExercisesResponseDto.builder()
                .exercises(exerciseItems)
                .build();
    }
    
    /**
     * 운동 측정 결과 저장
     * @param token JWT 토큰
     * @param dto 운동 측정 결과
     * @return 저장된 기록 ID
     */
    @Transactional
    public RecordResponseDto saveExerciseRecord(String token, RecordRequestDto dto) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. UserExercise 조회
        UserExercise userExercise = userExerciseRepository.findById(dto.getUser_exercise_id())
                .orElseThrow(() -> new RuntimeException("소유하지 않은 운동입니다"));
        
        // 4. 소유자 확인
        if (!userExercise.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("소유하지 않은 운동입니다");
        }
        
        // 5. 날짜 파싱
        LocalDateTime startedAt;
        try {
            startedAt = LocalDateTime.parse(dto.getStarted_at(), DATE_TIME_FORMATTER);
        } catch (Exception e) {
            throw new RuntimeException("날짜 형식이 올바르지 않습니다. yyyy-MM-dd HH:mm:ss 형식으로 입력하세요.");
        }
        
        // 6. 검증
        if (dto.getTotal_duration_sec() > 10800) {
            throw new RuntimeException("운동 시간은 3시간(10800초)을 초과할 수 없습니다");
        }
        if (dto.getTotal_count() > 100) {
            throw new RuntimeException("운동 횟수는 100회를 초과할 수 없습니다");
        }
        
        // 7. ExerciseSet 생성 및 저장
        ExerciseSet exerciseSet = ExerciseSet.builder()
                .userExercise(userExercise)
                .startedAt(startedAt)
                .totalDurationSec(dto.getTotal_duration_sec())
                .totalCount(dto.getTotal_count())
                .avgAccuracy(BigDecimal.valueOf(dto.getAvg_accuracy()))
                .videoPath(dto.getSave_path())  // 영상 경로 저장
                .build();
        
        ExerciseSet savedSet = exerciseSetRepository.save(exerciseSet);
        
        // 8. 응답 생성
        return RecordResponseDto.builder()
                .success(true)
                .result_code(201)
                .message("운동 기록이 성공적으로 저장되었습니다")
                .data(RecordDataDto.builder()
                        .record_id(savedSet.getId())
                        .build())
                .build();
    }
    
    /**
     * 운동 카테고리를 한글로 변환
     * @param category 운동 카테고리
     * @return 한글 카테고리
     */
    private String convertCategoryToKorean(Exercise.ExerciseCategory category) {
        switch (category) {
            case STAND:
                return "서서";
            case SIT:
                return "앉아서";
            case LIE:
                return "누워서";
            default:
                return category.name();
        }
    }
}
