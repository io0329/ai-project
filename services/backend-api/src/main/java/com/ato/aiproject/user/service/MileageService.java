package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.Exercise;
import com.ato.aiproject.core.entity.MileageLedger;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.entity.UserExercise;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.ExerciseRepository;
import com.ato.aiproject.core.repository.MileageLedgerRepository;
import com.ato.aiproject.core.repository.UserExerciseRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.MileageLedgerItemDto;
import com.ato.aiproject.user.dto.MileageLedgerResponseDto;
import com.ato.aiproject.user.dto.MileageResponseDto;
import com.ato.aiproject.user.dto.MileageShopItemDto;
import com.ato.aiproject.user.dto.MileageShopResponseDto;
import com.ato.aiproject.user.dto.SpendMileageResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MileageService {
    
    private final UserRepository userRepository;
    private final MileageLedgerRepository mileageLedgerRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserExerciseRepository userExerciseRepository;
    private final JwtUtil jwtUtil;
    
    /**
     * 마일리지 잔액 조회
     * @param token JWT 토큰
     * @return 마일리지 잔액
     */
    @Transactional(readOnly = true)
    public MileageResponseDto getMileageBalance(String token) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 마일리지 잔액 반환
        return MileageResponseDto.builder()
                .balance_mileage(user.getBalanceMileage())
                .build();
    }
    
    /**
     * 마일리지 내역 조회
     * @param token JWT 토큰
     * @param page 페이지 번호 (0부터 시작, null이면 전체 조회)
     * @return 마일리지 내역 목록
     */
    @Transactional(readOnly = true)
    public MileageLedgerResponseDto getMileageLedger(String token, Integer page) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 마일리지 내역 조회
        List<MileageLedger> ledgers;
        if (page == null) {
            // 페이지 파라미터가 없으면 전체 조회 (최신순)
            ledgers = mileageLedgerRepository.findByUserOrderByCreatedAtDesc(user);
        } else {
            // 페이징 설정 (한 페이지에 20개씩)
            Pageable pageable = PageRequest.of(page, 20);
            Page<MileageLedger> ledgerPage = mileageLedgerRepository.findByUserOrderByCreatedAtDesc(user, pageable);
            ledgers = ledgerPage.getContent();
        }
        
        // 4. DTO 변환
        List<MileageLedgerItemDto> ledgerItems = ledgers.stream()
                .map(ledger -> {
                    // direction: 1=적립(credit), 0=차감(debit)
                    String type = ledger.getDirection() == 1 ? "적립" : "사용";
                    // 사용일 때는 금액을 음수로
                    Integer amount = ledger.getDirection() == 1 ? 
                            ledger.getAmount() : -ledger.getAmount();
                    // ref_type을 한글 사유로 변환
                    String reason = convertRefTypeToReason(ledger.getRefType());
                    
                    return MileageLedgerItemDto.builder()
                            .type(type)
                            .amount(amount)
                            .reason(reason)
                            .date(ledger.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());
        
        // 5. 응답 생성
        return MileageLedgerResponseDto.builder()
                .mileage_history(ledgerItems)
                .build();
    }
    
    /**
     * ref_type을 한글 사유로 변환
     * @param refType 참조 타입
     * @return 한글 사유
     */
    private String convertRefTypeToReason(String refType) {
        switch (refType) {
            case "challenge_attendance":
                return "출석체크 미션 완료";
            case "challenge_class1":
                return "1단계 도전 미션 완료";
            case "challenge_class2":
                return "2단계 도전 미션 완료";
            case "challenge_class3":
                return "3단계 도전 미션 완료";
            case "user_exercise_unlock":
                return "'런지' 운동 구매";
            case "signup_bonus":
                return "회원가입 보너스";
            default:
                return refType; // 알 수 없는 타입은 그대로 반환
        }
    }
    
    /**
     * 마일리지 상점 조회
     * @param token JWT 토큰
     * @param page 페이지 번호 (0부터 시작, null이면 전체 조회)
     * @return 마일리지 상점 목록
     */
    @Transactional(readOnly = true)
    public MileageShopResponseDto getMileageShop(String token, Integer page) {
        // 1. JWT 토큰에서 로그인 아이디 추출 (인증 확인용)
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회 (인증된 사용자만 조회 가능)
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 마일리지로 구매 가능한 운동 목록 조회
        List<Exercise> exercises;
        if (page == null) {
            // 페이지 파라미터가 없으면 전체 조회 (가격 오름차순)
            exercises = exerciseRepository.findByPriceMileageIsNotNullOrderByPriceMileageAsc();
        } else {
            // 페이징 설정 (한 페이지에 20개씩)
            Pageable pageable = PageRequest.of(page, 20);
            Page<Exercise> exercisePage = exerciseRepository.findByPriceMileageIsNotNullOrderByPriceMileageAsc(pageable);
            exercises = exercisePage.getContent();
        }
        
        // 4. 이미 소유한 운동 제외 (해금되지 않은 운동만 표시)
        List<Exercise> availableExercises = exercises.stream()
                .filter(exercise -> !userExerciseRepository.existsByUserAndExercise(user, exercise))
                .collect(Collectors.toList());
        
        // 5. DTO 변환
        List<MileageShopItemDto> shopItems = availableExercises.stream()
                .map(exercise -> MileageShopItemDto.builder()
                        .user_exercise_id(exercise.getId())
                        .category(convertCategoryToKorean(exercise.getCategory()))
                        .exercise(exercise.getName())
                        .amount(exercise.getPriceMileage())
                        .build())
                .collect(Collectors.toList());
        
        // 6. 응답 생성
        return MileageShopResponseDto.builder()
                .mileage_shop(shopItems)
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
    
    /**
     * 마일리지 사용 (운동 구매/해금)
     * @param token JWT 토큰
     * @param exerciseId 구매할 운동 ID
     * @return 처리 후 마일리지 잔액과 운동 이름
     */
    @Transactional
    public SpendMileageResult spendMileage(String token, Long exerciseId) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 운동 조회
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 운동입니다"));
        
        // 4. 운동 가격 확인 (null이면 자동 해금이므로 구매 불가)
        if (exercise.getPriceMileage() == null) {
            throw new RuntimeException("이 운동은 자동 해금되므로 구매할 수 없습니다");
        }
        
        // 5. 이미 소유하고 있는지 확인
        if (userExerciseRepository.existsByUserAndExercise(user, exercise)) {
            throw new RuntimeException("이미 소유한 운동입니다");
        }
        
        // 6. 마일리지 잔액 확인
        if (user.getBalanceMileage() < exercise.getPriceMileage()) {
            throw new RuntimeException("마일리지가 부족합니다");
        }
        
        // 7. 마일리지 차감
        user.setBalanceMileage(user.getBalanceMileage() - exercise.getPriceMileage());
        userRepository.save(user);
        
        // 8. 마일리지 내역 생성 (차감)
        MileageLedger mileageLedger = MileageLedger.builder()
                .user(user)
                .amount(exercise.getPriceMileage())
                .direction(0)  // 0=차감(debit)
                .refType("user_exercise_unlock")
                .refId(exerciseId)
                .build();
        mileageLedgerRepository.save(mileageLedger);
        
        // 9. UserExercise 생성 (운동 해금)
        UserExercise userExercise = UserExercise.builder()
                .user(user)
                .exercise(exercise)
                .unlockedAt(java.time.LocalDateTime.now())
                .mileageLedger(mileageLedger)
                .build();
        userExerciseRepository.save(userExercise);
        
        // 10. 응답 생성
        SpendMileageResponseDto responseDto = SpendMileageResponseDto.builder()
                .new_balance_mileage(user.getBalanceMileage())
                .build();
        
        return new SpendMileageResult(responseDto, exercise.getName());
    }
    
    /**
     * 마일리지 사용 결과를 담는 내부 클래스
     */
    @lombok.Getter
    @lombok.AllArgsConstructor
    public static class SpendMileageResult {
        private SpendMileageResponseDto response;
        private String exerciseName;
    }
}
