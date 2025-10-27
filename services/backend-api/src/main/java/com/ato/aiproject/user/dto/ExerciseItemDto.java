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
    private Long user_exercise_id;
    private String category;
    private String exercise;  // name -> exercise로 변경
    private Boolean is_unlocked;
}

