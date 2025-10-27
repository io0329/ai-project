package com.ato.aiproject.admin.dto;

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
public class AdminExerciseDetailResponseDto {
    private Boolean success;
    private Integer result_code;
    private String message;
    private AdminExerciseDetailDto exercise_detail;
}

