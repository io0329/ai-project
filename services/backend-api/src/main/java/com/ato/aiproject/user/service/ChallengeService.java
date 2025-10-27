package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.Challenge;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.ChallengeRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.ChallengeItemDto;
import com.ato.aiproject.user.dto.ChallengesResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final UserRepository userRepository;
    private final ChallengeRepository challengeRepository;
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
        
        // 출석 챌린지
        challenges.add(ChallengeItemDto.builder()
                .quest_title("오늘의 첫 로그인")
                .quest_type("LOGIN")
                .target_value(1)
                .current_value(challenge.getAchievedAttendance() ? 1 : 0)
                .reward_mileage(50)
                .status(getStatus(challenge.getAchievedAttendance(), challenge.getReceivedAttendanceMileage()))
                .build());
        
        // Class1 챌린지
        challenges.add(ChallengeItemDto.builder()
                .quest_title("운동 1회 완료하기")
                .quest_type("REPS")
                .target_value(1)
                .current_value(challenge.getAchievedClass1() ? 1 : 0)
                .reward_mileage(100)
                .status(getStatus(challenge.getAchievedClass1(), challenge.getReceivedClass1Mileage()))
                .build());
        
        // Class2 챌린지
        challenges.add(ChallengeItemDto.builder()
                .quest_title("운동 3회 완료하기")
                .quest_type("REPS")
                .target_value(3)
                .current_value(challenge.getAchievedClass2() ? 3 : 0)
                .reward_mileage(200)
                .status(getStatus(challenge.getAchievedClass2(), challenge.getReceivedClass2Mileage()))
                .build());
        
        // Class3 챌린지
        challenges.add(ChallengeItemDto.builder()
                .quest_title("운동 5회 완료하기")
                .quest_type("REPS")
                .target_value(5)
                .current_value(challenge.getAchievedClass3() ? 5 : 0)
                .reward_mileage(300)
                .status(getStatus(challenge.getAchievedClass3(), challenge.getReceivedClass3Mileage()))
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
     * @return 상태 (COMPLETED, IN_PROGRESS, NOT_STARTED)
     */
    private String getStatus(Boolean achieved, Object receivedMileage) {
        if (achieved && receivedMileage != null) {
            return "COMPLETED";
        } else if (achieved && receivedMileage == null) {
            return "IN_PROGRESS";
        } else {
            return "NOT_STARTED";
        }
    }
}
