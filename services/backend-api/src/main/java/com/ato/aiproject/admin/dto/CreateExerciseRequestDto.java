package com.ato.aiproject.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateExerciseRequestDto {
    
    @NotBlank(message = "운동 이름은 필수입니다")
    private String name;
    
    @NotBlank(message = "운동 분류는 필수입니다")
    private String category;
    
    @NotBlank(message = "운동 설명은 필수입니다")
    private String description;
    
    @NotNull(message = "마일리지는 필수입니다")
    private Integer price_mileage;
    
    @NotNull(message = "AI 모델 ID는 필수입니다")
    private Long ai_model_id;
    
    private String sample_video_url;  // Optional
}

