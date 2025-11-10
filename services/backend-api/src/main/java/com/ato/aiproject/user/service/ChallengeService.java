package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.Challenge;
import com.ato.aiproject.core.entity.ExerciseSet;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.entity.UserExercise;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.ChallengeRepository;
import com.ato.aiproject.core.repository.ExerciseSetRepository;
import com.ato.aiproject.core.repository.UserExerciseRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.ChallengeItemDto;
import com.ato.aiproject.user.dto.ChallengesResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final UserRepository userRepository;
    private final ChallengeRepository challengeRepository;
    private final ExerciseSetRepository exerciseSetRepository;
    private final UserExerciseRepository userExerciseRepository;
    private final JwtUtil jwtUtil;

    /**
     * 오늘의 챌린지 목록 조회
     * @param token JWT 토큰
     * @return 챌린지 목록
     */
    @Transactional(readOnly = true)
    public ChallengesResponseDto getChallenges(String token) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 오늘 날짜의 챌린지 조회
        LocalDate today = LocalDate.now();
        Challenge challenge = challengeRepository.findByUserAndChallengeDate(user, today)
                .orElse(null);
        
        // 4. 챌린지 목록 생성
        List<ChallengeItemDto> challenges = new ArrayList<>();
        
        if (challenge == null) {
            // 챌린지가 없으면 빈 목록 반환
            return ChallengesResponseDto.builder()
                    .success(true)
                    .result_code(200)
                    .message("오늘의 챌린지 조회 성공")
                    .challenges(challenges)
                    .build();
        }
        
        // 실시간 진행 상황 계산
        int todayTotalCount = (int) getTodayTotalExerciseCount(user, today);
        int todayHighAccuracyCount = (int) getTodayHighAccuracyCount(user, today);
        int todayTotalDuration = (int) getTodayTotalDuration(user, today);
        
        // 퀘스트 1: 출석 체크
        int attendanceValue = challenge.getAchievedAttendance() ? 1 : 0;
        challenges.add(ChallengeItemDto.builder()
                .quest_title("오늘의 첫 운동하기")
                .quest_type("ATTENDANCE")
                .target_value(1)
                .current_value(attendanceValue)
                .reward_mileage(50)
                .status(getStatus(challenge.getAchievedAttendance(), challenge.getReceivedAttendanceMileage(), attendanceValue, 1))
                .build());
        
        // 퀘스트 2: 운동 20회 달성
        int repsValue = Math.min(todayTotalCount, 20);
        challenges.add(ChallengeItemDto.builder()
                .quest_title("운동 20회 완료하기")
                .quest_type("REPS")
                .target_value(20)
                .current_value(repsValue)  // 실시간 카운트
                .reward_mileage(50)
                .status(getStatus(challenge.getAchievedClass1(), challenge.getReceivedClass1Mileage(), repsValue, 20))
                .build());
        
        // 퀘스트 3: 정확도 80% 이상 3회
        int accuracyValue = Math.min(todayHighAccuracyCount, 3);
        challenges.add(ChallengeItemDto.builder()
                .quest_title("정확도 80% 이상 3회 달성")
                .quest_type("ACCURACY")
                .target_value(3)
                .current_value(accuracyValue)  // 실시간 카운트
                .reward_mileage(50)
                .status(getStatus(challenge.getAchievedClass2(), challenge.getReceivedClass2Mileage(), accuracyValue, 3))
                .build());
        
        // 퀘스트 4: 운동 시간 5분(300초) 이상
        int durationValue = Math.min(todayTotalDuration, 300);
        challenges.add(ChallengeItemDto.builder()
                .quest_title("운동 시간 5분 이상 달성")
                .quest_type("DURATION")
                .target_value(300)
                .current_value(durationValue)  // 실시간 카운트
                .reward_mileage(50)
                .status(getStatus(challenge.getAchievedClass3(), challenge.getReceivedClass3Mileage(), durationValue, 300))
                .build());
        
        // 5. 응답 생성
        return ChallengesResponseDto.builder()
                .success(true)
                .result_code(200)
                .message("오늘의 챌린지 조회 성공")
                .challenges(challenges)
                .build();
    }
    
    /**
     * 챌린지 상태 계산
     * @param achieved 달성 여부
     * @param receivedMileage 보상 수령 여부
     * @param currentValue 현재 진행값
     * @param targetValue 목표값
     * @return 상태 (COMPLETED, IN_PROGRESS, NOT_STARTED)
     */
    private String getStatus(Boolean achieved, Object receivedMileage, int currentValue, int targetValue) {
        // 달성 완료 + 보상 수령 = COMPLETED
        if (achieved && receivedMileage != null) {
            return "COMPLETED";
        }
        // 진행 중 (0 < current < target)
        if (currentValue > 0 && currentValue < targetValue) {
            return "IN_PROGRESS";
        }
        // 달성했지만 보상 미수령 = IN_PROGRESS (API 호출하면 자동 수령되므로 거의 발생하지 않음)
        if (achieved && receivedMileage == null) {
            return "IN_PROGRESS";
        }
        // 아무것도 안함
        return "NOT_STARTED";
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
}
