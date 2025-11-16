package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.Challenge;
import com.ato.aiproject.core.entity.ExerciseSet;
import com.ato.aiproject.core.entity.MileageLedger;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.entity.UserExercise;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.ChallengeRepository;
import com.ato.aiproject.core.repository.ExerciseSetRepository;
import com.ato.aiproject.core.repository.MileageLedgerRepository;
import com.ato.aiproject.core.repository.UserExerciseRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.ExerciseRecordItemDto;
import com.ato.aiproject.user.dto.ExerciseRecordsResponseDto;
import com.ato.aiproject.user.dto.RecordDataDto;
import com.ato.aiproject.user.dto.RecordRequestDto;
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
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordService {
    
    private final UserRepository userRepository;
    private final ExerciseSetRepository exerciseSetRepository;
    private final UserExerciseRepository userExerciseRepository;
    private final ChallengeRepository challengeRepository;
    private final MileageLedgerRepository mileageLedgerRepository;
    private final JwtUtil jwtUtil;
    
    private static final int QUEST_REWARD = 50;  // 퀘스트당 50p
    
    private static final int PAGE_SIZE = 10;  // 한 페이지당 10개
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 운동 기록 목록 조회
     * @param token JWT 토큰
     * @param page 페이지 번호 (null이면 전체 조회)
     * @param exerciseId 운동 ID (null이면 전체 운동)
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
        if (page == null) {
            // 전체 조회
            List<ExerciseSet> allRecords;
            if (exerciseId != null) {
                allRecords = exerciseSetRepository.findByUserAndExerciseOrderByStartedAtDesc(user, exerciseId);
            } else {
                allRecords = exerciseSetRepository.findByUserOrderByStartedAtDesc(user);
            }
            
            List<ExerciseRecordItemDto> recordItems = allRecords.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
            
            return ExerciseRecordsResponseDto.builder()
                    .total_pages(1)
                    .records(recordItems)
                    .build();
        } else {
            // 페이징 조회
            Pageable pageable = PageRequest.of(page, PAGE_SIZE);
            Page<ExerciseSet> pagedRecords;
            
            if (exerciseId != null) {
                pagedRecords = exerciseSetRepository.findByUserAndExerciseOrderByStartedAtDesc(user, exerciseId, pageable);
            } else {
                pagedRecords = exerciseSetRepository.findByUserOrderByStartedAtDesc(user, pageable);
            }
            
            List<ExerciseRecordItemDto> recordItems = pagedRecords.getContent().stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
            
            return ExerciseRecordsResponseDto.builder()
                    .total_pages(pagedRecords.getTotalPages())
                    .records(recordItems)
                    .build();
        }
    }
    
    /**
     * ExerciseSet 엔티티를 DTO로 변환
     */
    private ExerciseRecordItemDto convertToDto(ExerciseSet exerciseSet) {
        return ExerciseRecordItemDto.builder()
                .record_id(exerciseSet.getId())
                .exercise_name(exerciseSet.getUserExercise().getExercise().getName())
                .exercise_category(getCategoryKoreanName(exerciseSet.getUserExercise().getExercise().getCategory()))
                .started_at(exerciseSet.getStartedAt().format(DATE_FORMATTER))
                .total_duration_sec(exerciseSet.getTotalDurationSec())
                .total_count(exerciseSet.getTotalCount())
                .avg_accuracy(exerciseSet.getAvgAccuracy())
                .video_path(exerciseSet.getVideoPath())
                .build();
    }
    
    /**
     * 운동 기록 저장
     * @param token JWT 토큰
     * @param dto 운동 기록 데이터
     * @return 생성된 기록 ID
     */
    @Transactional
    public RecordDataDto saveExerciseRecord(String token, RecordRequestDto dto) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. UserExercise 조회 및 권한 확인
        UserExercise userExercise = userExerciseRepository.findById(dto.getUser_exercise_id())
                .orElseThrow(() -> new RuntimeException("운동 정보를 찾을 수 없습니다"));
        
        // 사용자가 이 운동을 소유하고 있는지 확인
        if (!userExercise.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("해당 운동에 대한 권한이 없습니다");
        }
        
        // 운동이 해금되어 있는지 확인
        if (userExercise.getUnlockedAt() == null) {
            throw new RuntimeException("해금되지 않은 운동입니다");
        }
        
        // 4. 날짜 문자열을 LocalDateTime으로 변환
        LocalDateTime startedAt;
        try {
            startedAt = LocalDateTime.parse(dto.getStarted_at(), DATE_FORMATTER);
        } catch (Exception e) {
            throw new RuntimeException("날짜 형식이 올바르지 않습니다. yyyy-MM-dd HH:mm:ss 형식으로 입력해주세요.");
        }
        
        // 5. ExerciseSet 엔티티 생성 및 저장
        ExerciseSet exerciseSet = ExerciseSet.builder()
                .userExercise(userExercise)
                .startedAt(startedAt)
                .totalDurationSec(dto.getTotal_duration_sec())
                .totalCount(dto.getTotal_count())
                .avgAccuracy(BigDecimal.valueOf(dto.getAvg_accuracy()))
                .videoPath(dto.getSave_path())
                .build();
        
        ExerciseSet savedSet = exerciseSetRepository.save(exerciseSet);
        
        // 6. 일일퀘스트 자동 체크 및 보상 지급
        checkAndRewardDailyQuests(user, savedSet);
        
        // 7. 응답 생성
        return RecordDataDto.builder()
                .record_id(savedSet.getId())
                .build();
    }
    
    /**
     * 일일퀘스트 체크 및 자동 보상 지급
     */
    private void checkAndRewardDailyQuests(User user, ExerciseSet newRecord) {
        LocalDate today = LocalDate.now();
        
        // 오늘의 챌린지 조회 또는 생성
        Challenge challenge = challengeRepository.findByUserAndChallengeDate(user, today)
                .orElseGet(() -> {
                    Challenge newChallenge = Challenge.builder()
                            .user(user)
                            .challengeDate(today)
                            .achievedAttendance(false)
                            .achievedClass1(false)
                            .achievedClass2(false)
                            .achievedClass3(false)
                            .build();
                    return challengeRepository.save(newChallenge);
                });
        
        // 퀘스트 1: 출석 체크 (첫 운동 기록 시)
        if (!challenge.getAchievedAttendance() && challenge.getReceivedAttendanceMileage() == null) {
            challenge.setAchievedAttendance(true);
            MileageLedger mileage = giveMileageReward(user, QUEST_REWARD, "일일퀘스트: 출석 체크");
            challenge.setReceivedAttendanceMileage(mileage);
        }
        
        // 퀘스트 2: 오늘 운동 20회 달성
        if (!challenge.getAchievedClass1() || challenge.getReceivedClass1Mileage() == null) {
            long todayTotalCount = getTodayTotalExerciseCount(user, today);
            if (todayTotalCount >= 20 && challenge.getReceivedClass1Mileage() == null) {
                challenge.setAchievedClass1(true);
                MileageLedger mileage = giveMileageReward(user, QUEST_REWARD, "일일퀘스트: 운동 20회 달성");
                challenge.setReceivedClass1Mileage(mileage);
            }
        }
        
        // 퀘스트 3: 오늘 정확도 80% 이상 3회 달성
        if (!challenge.getAchievedClass2() || challenge.getReceivedClass2Mileage() == null) {
            long highAccuracyCount = getTodayHighAccuracyCount(user, today);
            if (highAccuracyCount >= 3 && challenge.getReceivedClass2Mileage() == null) {
                challenge.setAchievedClass2(true);
                MileageLedger mileage = giveMileageReward(user, QUEST_REWARD, "일일퀘스트: 정확도 80% 3회 달성");
                challenge.setReceivedClass2Mileage(mileage);
            }
        }
        
        // 퀘스트 4: 오늘 운동 시간 5분(300초) 이상 달성
        if (!challenge.getAchievedClass3() || challenge.getReceivedClass3Mileage() == null) {
            long todayTotalDuration = getTodayTotalDuration(user, today);
            if (todayTotalDuration >= 300 && challenge.getReceivedClass3Mileage() == null) {
                challenge.setAchievedClass3(true);
                MileageLedger mileage = giveMileageReward(user, QUEST_REWARD, "일일퀘스트: 운동 시간 5분 이상 달성");
                challenge.setReceivedClass3Mileage(mileage);
            }
        }
        
        challengeRepository.save(challenge);
    }
    
    /**
     * 오늘 총 운동 횟수 계산
     */
    private long getTodayTotalExerciseCount(User user, LocalDate today) {
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        
        List<UserExercise> userExercises = userExerciseRepository.findByUser(user);
        List<Long> userExerciseIds = userExercises.stream()
                .map(UserExercise::getId)
                .collect(Collectors.toList());
        
        if (userExerciseIds.isEmpty()) {
            return 0;
        }
        
        List<ExerciseSet> todayRecords = exerciseSetRepository
                .findByUserExerciseIdInAndStartedAtAfterOrderByStartedAtAsc(userExerciseIds, startOfDay)
                .stream()
                .filter(set -> set.getStartedAt().isBefore(endOfDay))
                .collect(Collectors.toList());
        
        return todayRecords.stream()
                .mapToLong(ExerciseSet::getTotalCount)
                .sum();
    }
    
    /**
     * 오늘 정확도 80% 이상 기록 개수
     */
    private long getTodayHighAccuracyCount(User user, LocalDate today) {
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        
        List<UserExercise> userExercises = userExerciseRepository.findByUser(user);
        List<Long> userExerciseIds = userExercises.stream()
                .map(UserExercise::getId)
                .collect(Collectors.toList());
        
        if (userExerciseIds.isEmpty()) {
            return 0;
        }
        
        List<ExerciseSet> todayRecords = exerciseSetRepository
                .findByUserExerciseIdInAndStartedAtAfterOrderByStartedAtAsc(userExerciseIds, startOfDay)
                .stream()
                .filter(set -> set.getStartedAt().isBefore(endOfDay))
                .collect(Collectors.toList());
        
        return todayRecords.stream()
                .filter(set -> set.getAvgAccuracy().compareTo(BigDecimal.valueOf(80)) >= 0)
                .count();
    }
    
    /**
     * 오늘 총 운동 시간 계산 (초 단위)
     */
    private long getTodayTotalDuration(User user, LocalDate today) {
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        
        List<UserExercise> userExercises = userExerciseRepository.findByUser(user);
        List<Long> userExerciseIds = userExercises.stream()
                .map(UserExercise::getId)
                .collect(Collectors.toList());
        
        if (userExerciseIds.isEmpty()) {
            return 0;
        }
        
        List<ExerciseSet> todayRecords = exerciseSetRepository
                .findByUserExerciseIdInAndStartedAtAfterOrderByStartedAtAsc(userExerciseIds, startOfDay)
                .stream()
                .filter(set -> set.getStartedAt().isBefore(endOfDay))
                .collect(Collectors.toList());
        
        return todayRecords.stream()
                .mapToLong(ExerciseSet::getTotalDurationSec)
                .sum();
    }
    
    /**
     * 마일리지 보상 지급
     */
    private MileageLedger giveMileageReward(User user, int amount, String description) {
        // 사용자 마일리지 증가
        user.setBalanceMileage(user.getBalanceMileage() + amount);
        userRepository.save(user);
        
        // 마일리지 내역 생성
        MileageLedger ledger = MileageLedger.builder()
                .user(user)
                .amount(amount)
                .direction(1)  // 1 = 적립
                .refType(description)
                .refId(0L)  // 퀘스트는 참조 ID 없음
                .build();
        
        return mileageLedgerRepository.save(ledger);
    }
    
    /**
     * 운동 카테고리를 한글로 변환
     */
    private String getCategoryKoreanName(com.ato.aiproject.core.entity.Exercise.ExerciseCategory category) {
        return switch (category) {
            case STAND -> "서서";
            case SIT -> "앉아서";
            case LIE -> "누워서";
        };
    }
}
