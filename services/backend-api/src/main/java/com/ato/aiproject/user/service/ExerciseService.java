package com.ato.aiproject.user.service;

import com.ato.aiproject.core.entity.Exercise;
import com.ato.aiproject.core.entity.User;
import com.ato.aiproject.core.entity.UserExercise;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.ExerciseRepository;
import com.ato.aiproject.core.repository.UserExerciseRepository;
import com.ato.aiproject.core.repository.UserRepository;
import com.ato.aiproject.user.dto.ExerciseItemDto;
import com.ato.aiproject.user.dto.ExercisesResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserExerciseRepository userExerciseRepository;
    private final JwtUtil jwtUtil;

    /**
     * 운동 목록 조회 (전체 운동 + 해금 여부)
     * @param token JWT 토큰
     * @return 운동 목록
     */
    @Transactional(readOnly = true)
    public ExercisesResponseDto getExercises(String token) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);
        
        // 2. 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        // 3. 전체 운동 목록 조회
        List<Exercise> allExercises = exerciseRepository.findAll();
        
        // 4. 각 운동의 해금 여부 확인 및 DTO 변환
        List<ExerciseItemDto> exerciseItems = allExercises.stream()
                .map(exercise -> {
                    // 사용자가 이 운동을 소유하고 있는지 확인
                    UserExercise userExercise = userExerciseRepository
                            .findByUserAndExercise(user, exercise)
                            .orElse(null);
                    
                    boolean isUnlocked = userExercise != null;
                    Long userExerciseId = isUnlocked ? userExercise.getId() : null;
                    
                    return ExerciseItemDto.builder()
                            .exercise_id(exercise.getId())
                            .user_exercise_id(userExerciseId)
                            .category(convertCategoryToKorean(exercise.getCategory()))
                            .exercise(exercise.getName())
                            .is_unlocked(isUnlocked)
                            .build();
                })
                .collect(Collectors.toList());
        
        // 5. 응답 생성
        return ExercisesResponseDto.builder()
                .exercises(exerciseItems)
                .build();
    }
    
    /**
     * 운동 카테고리를 한글로 변환
     */
    private String convertCategoryToKorean(Exercise.ExerciseCategory category) {
        switch (category) {
            case STAND:
                return "서서";
            case LIE:
                return "누워서";
            case SIT:
                return "앉아서";
            default:
                return category.name();
        }
    }
}
