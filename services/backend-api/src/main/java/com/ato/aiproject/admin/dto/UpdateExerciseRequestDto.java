package com.ato.aiproject.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateExerciseRequestDto {
    
    private String category;  // Optional
    private String description;  // Optional
    private Integer price_mileage;  // Optional
}

