package com.ato.aiproject.admin.service;

import com.ato.aiproject.admin.dto.*;
import com.ato.aiproject.core.entity.Admin;
import com.ato.aiproject.core.entity.EditLog;
import com.ato.aiproject.core.entity.DeleteLog;
import com.ato.aiproject.core.entity.Exercise;
import com.ato.aiproject.core.jwt.JwtUtil;
import com.ato.aiproject.core.repository.AdminRepository;
import com.ato.aiproject.core.repository.EditLogRepository;
import com.ato.aiproject.core.repository.DeleteLogRepository;
import com.ato.aiproject.core.repository.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminExerciseService {

    private final AdminRepository adminRepository;
    private final ExerciseRepository exerciseRepository;
    private final EditLogRepository editLogRepository;
    private final DeleteLogRepository deleteLogRepository;
    private final JwtUtil jwtUtil;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 전체 운동 목록 조회
     * @param token JWT 토큰
     * @param page 페이지 번호 (Optional, null이면 전체 조회)
     * @return 운동 목록
     */
    @Transactional(readOnly = true)
    public AdminExercisesResponseDto getAllExercises(String token, Integer page) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);

        // 2. 관리자 조회
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));

        // 3. 운동 목록 조회
        List<Exercise> exercises;
        if (page != null) {
            // 페이징 처리 (한 페이지에 20개씩)
            Pageable pageable = PageRequest.of(page, 20);
            Page<Exercise> exercisePage = exerciseRepository.findAll(pageable);
            exercises = exercisePage.getContent();
        } else {
            // 전체 조회
            exercises = exerciseRepository.findAll();
        }

        // 4. DTO 변환
        List<AdminExerciseItemDto> exerciseItems = exercises.stream()
                .map(exercise -> AdminExerciseItemDto.builder()
                        .exercise_id(exercise.getId())
                        .name(exercise.getName())
                        .category(convertCategoryToKorean(exercise.getCategory()))
                        .price_mileage(exercise.getPriceMileage() != null ? exercise.getPriceMileage() : 0)
                        .build())
                .collect(Collectors.toList());

        // 5. 응답 생성
        return AdminExercisesResponseDto.builder()
                .success(true)
                .result_code(200)
                .message("운동 목록 조회 성공")
                .data(AdminExercisesDataDto.builder()
                        .exercises(exerciseItems)
                        .build())
                .build();
    }

    /**
     * 특정 운동 상세 정보 조회
     * @param token JWT 토큰
     * @param exerciseId 운동 ID
     * @return 운동 상세 정보
     */
    @Transactional(readOnly = true)
    public AdminExerciseDetailResponseDto getExerciseDetail(String token, Long exerciseId) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);

        // 2. 관리자 조회
        adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));

        // 3. 운동 조회
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 운동입니다"));

        // 4. DTO 변환
        AdminExerciseDetailDto detailDto = AdminExerciseDetailDto.builder()
                .exercise_id(exercise.getId())
                .name(exercise.getName())
                .category(convertCategoryToKorean(exercise.getCategory()))
                .description(exercise.getDescription())
                .price_mileage(exercise.getPriceMileage() != null ? exercise.getPriceMileage() : 500)
                .ai_model_id(exercise.getAiModel() != null ? exercise.getAiModel().getId() : null)
                .sample_video_url(exercise.getSampleVideoUrl())
                .created_at(exercise.getCreatedAt().format(DATE_TIME_FORMATTER))
                .build();

        // 5. 응답 생성
        return AdminExerciseDetailResponseDto.builder()
                .success(true)
                .result_code(200)
                .message("운동 상세 정보 조회 성공")
                .exercise_detail(detailDto)
                .build();
    }

    /**
     * 신규 운동 추가
     * @param token JWT 토큰
     * @param dto 운동 정보
     * @return 생성된 운동 정보
     */
    @Transactional
    public CreateExerciseResponseDto createExercise(String token, CreateExerciseRequestDto dto) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);

        // 2. 관리자 조회
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));

        // 3. 카테고리 변환 및 검증
        Exercise.ExerciseCategory category;
        try {
            category = convertKoreanToCategory(dto.getCategory());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("유효하지 않은 카테고리입니다. '서서', '앉아서', '누워서' 중 하나를 입력하세요.");
        }

        // 4. sample_video_url 기본값 설정
        String sampleVideoUrl = dto.getSample_video_url();
        if (sampleVideoUrl == null || sampleVideoUrl.isEmpty()) {
            sampleVideoUrl = "https://storage.server.com/samples/default.mp4";
        }

        // 5. Exercise 엔티티 생성
        Exercise exercise = Exercise.builder()
                .name(dto.getName())
                .category(category)
                .description(dto.getDescription())
                .priceMileage(dto.getPrice_mileage())
                .sampleVideoUrl(sampleVideoUrl)
                .build();

        // 6. 저장
        Exercise savedExercise = exerciseRepository.save(exercise);

        // 7. 로그 기록
        saveEditLog(admin.getId(), EditLog.ActionType.INSERT, "EXERCISES", savedExercise.getId(), 
                    "NAME","", savedExercise.getName(), "신규 운동 추가: " + savedExercise.getName());

        // 8. 응답 생성
        return CreateExerciseResponseDto.builder()
                .success(true)
                .result_code(201)
                .message("신규 운동이 성공적으로 추가되었습니다")
                .data(CreateExerciseDataDto.builder()
                        .new_exercise_info(NewExerciseInfoDto.builder()
                                .id(savedExercise.getId())
                                .name(savedExercise.getName())
                                .build())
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

    /**
     * 운동 정보 수정
     * @param token JWT 토큰
     * @param exerciseId 운동 ID
     * @param dto 수정할 운동 정보
     * @return 수정된 운동 정보
     */
    @Transactional
    public UpdateExerciseResponseDto updateExercise(String token, Long exerciseId, UpdateExerciseRequestDto dto) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);

        // 2. 관리자 조회
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));

        // 3. 운동 조회
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 운동입니다"));

        // 4. 수정할 필드가 있는지 확인
        boolean hasChanges = false;

        // 5. category 수정
        if (dto.getCategory() != null && !dto.getCategory().isEmpty()) {
        try {
            Exercise.ExerciseCategory newCategory = convertKoreanToCategory(dto.getCategory());
            String oldCategoryStr = convertCategoryToKorean(exercise.getCategory()); // <-- 수정 전 값
            String newCategoryStr = dto.getCategory();

            // 실제 값이 변경되었는지 확인
            if (!newCategory.equals(exercise.getCategory())) {
                exercise.setCategory(newCategory);
                hasChanges = true;
                // 로그 기록
                saveEditLog(admin.getId(), EditLog.ActionType.UPDATE, "EXERCISES", exerciseId,
                           "CATEGORY", oldCategoryStr, newCategoryStr, "운동 카테고리 수정"); // <-- beforeValue 추가
            }
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("유효하지 않은 카테고리입니다. '서서', '앉아서', '누워서' 중 하나를 입력하세요.");
        }
    }

    // 6. description 수정
    if (dto.getDescription() != null && !dto.getDescription().isEmpty()) {
        String oldDescription = exercise.getDescription(); // <-- 수정 전 값
        String newDescription = dto.getDescription();

        // 실제 값이 변경되었는지 확인
        if (!newDescription.equals(oldDescription)) {
            exercise.setDescription(newDescription);
            hasChanges = true;
            // 로그 기록
            saveEditLog(admin.getId(), EditLog.ActionType.UPDATE, "EXERCISES", exerciseId,
                       "DESCRIPTION", oldDescription, newDescription, "운동 설명 수정"); // <-- beforeValue 추가
        }
    }

    // 7. price_mileage 수정
    if (dto.getPrice_mileage() != null) {
        Integer oldPrice = exercise.getPriceMileage(); // <-- 수정 전 값
        Integer newPrice = dto.getPrice_mileage();

        // 실제 값이 변경되었는지 확인
        if (!newPrice.equals(oldPrice)) {
            exercise.setPriceMileage(newPrice);
            hasChanges = true;
            // 로그 기록
            saveEditLog(admin.getId(), EditLog.ActionType.UPDATE, "EXERCISES", exerciseId,
                       "PRICE_MILEAGE", String.valueOf(oldPrice), String.valueOf(newPrice), "운동 가격 수정"); // <-- beforeValue 추가
        }
    }

        // 8. 변경사항이 없으면 에러
        if (!hasChanges) {
            throw new RuntimeException("수정할 정보가 없습니다");
        }

        // 9. 저장
        Exercise updatedExercise = exerciseRepository.save(exercise);

        // 10. 응답 생성
        return UpdateExerciseResponseDto.builder()
                .success(true)
                .result_code(200)
                .message("운동 정보가 성공적으로 수정되었습니다")
                .data(UpdateExerciseDataDto.builder()
                        .updated_exercise_info(UpdatedExerciseInfoDto.builder()
                                .exercise_id(updatedExercise.getId())
                                .name(updatedExercise.getName())
                                .category(convertCategoryToKorean(updatedExercise.getCategory()))
                                .description(updatedExercise.getDescription())
                                .price_mileage(updatedExercise.getPriceMileage())
                                .build())
                        .build())
                .build();
    }

    /**
     * 운동 삭제
     * @param token JWT 토큰
     * @param exerciseId 운동 ID
     * @return 삭제 결과
     */
    @Transactional
    public DeleteExerciseResponseDto deleteExercise(String token, Long exerciseId) {
        // 1. JWT 토큰에서 로그인 아이디 추출
        String loginId = jwtUtil.getLoginIdFromToken(token);

        // 2. 관리자 조회
        Admin admin = adminRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("관리자를 찾을 수 없습니다"));

        // 3. 운동 조회
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 운동입니다"));

        String exerciseName = exercise.getName();

        // 4. 삭제
        exerciseRepository.delete(exercise);

        // 5. 삭제 로그 기록
        saveDeleteLog(admin.getId(), "EXERCISES", exerciseId, "운동 삭제: " + exerciseName);

        // 6. 응답 생성
        return DeleteExerciseResponseDto.builder()
                .success(true)
                .result_code(200)
                .message("운동 정보가 성공적으로 삭제되었습니다")
                .build();
    }

    /**
     * 한글 카테고리를 Enum으로 변환
     * @param koreanCategory 한글 카테고리
     * @return Exercise.ExerciseCategory
     */
    private Exercise.ExerciseCategory convertKoreanToCategory(String koreanCategory) {
        switch (koreanCategory) {
            case "서서":
                return Exercise.ExerciseCategory.STAND;
            case "앉아서":
                return Exercise.ExerciseCategory.SIT;
            case "누워서":
                return Exercise.ExerciseCategory.LIE;
            case "STAND":
                return Exercise.ExerciseCategory.STAND;
            case "SIT":
                return Exercise.ExerciseCategory.SIT;
            case "LIE":
                return Exercise.ExerciseCategory.LIE;
            default:
                throw new IllegalArgumentException("유효하지 않은 카테고리입니다");
        }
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
            .beforeValue(beforeValue) // <-- 이 부분 추가
            .afterValue(afterValue)   // (파라미터 이름을 value -> afterValue로 명확히 변경)
            .editedAt(LocalDateTime.now())
            .description(description)
            .build();

    editLogRepository.save(log);
}

    /**
     * 삭제 로그 저장
     */
    private void saveDeleteLog(Long adminId, String tableName, Long targetId, String reason) {
        DeleteLog log = DeleteLog.builder()
                .adminId(adminId)
                .deletedTable(tableName)
                .deletedId(targetId)
                .deletedAt(LocalDateTime.now())
                .reason(reason)
                .build();
        
        deleteLogRepository.save(log);
    }
}
