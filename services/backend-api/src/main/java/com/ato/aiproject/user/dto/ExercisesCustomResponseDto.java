package com.ato.aiproject.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExercisesCustomResponseDto {
    
    @JsonProperty("success")
    private Boolean success;
    
    @JsonProperty("result_code")
    private Integer resultCode;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("exercises")
    private List<ExerciseItemDto> exercises;
    
    public static ExercisesCustomResponseDto success(String message, List<ExerciseItemDto> exercises) {
        return ExercisesCustomResponseDto.builder()
                .success(true)
                .resultCode(200)
                .message(message)
                .exercises(exercises)
                .build();
    }
    
    public static ExercisesCustomResponseDto error(Integer code, String message) {
        return ExercisesCustomResponseDto.builder()
                .success(false)
                .resultCode(code)
                .message(message)
                .build();
    }
}
