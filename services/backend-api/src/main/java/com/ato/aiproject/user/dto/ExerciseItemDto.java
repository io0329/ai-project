package com.ato.aiproject.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseItemDto {

    // 🔻🔻🔻 [수정] 이 필드를 추가하세요 🔻🔻🔻
    private Long exercise_id; // (마스터 운동 ID, 예: 15, 50, 52)
    // 🔺🔺🔺 [수정] 🔺🔺🔺

    private Long user_exercise_id; // (유저 해금 ID, 예: 89, 95)
    private String category;
    private String exercise;  // (운동 이름)
    private Boolean is_unlocked;
}