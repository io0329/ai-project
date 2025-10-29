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
public class AdminExerciseDetailDto {
    private Long exercise_id;
    private String name;
    private String category;
    private String description;
    private Integer price_mileage;
    private Long ai_model_id;
    private String sample_video_url;
    private String created_at;
}

