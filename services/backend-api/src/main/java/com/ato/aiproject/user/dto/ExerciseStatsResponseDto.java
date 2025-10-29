package com.ato.aiproject.user.dto;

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
public class ExerciseStatsResponseDto {
    private String type;  // "정확도 필터" (고정값)
    private String period;  // "weekly" 또는 "monthly"
    private List<ExerciseStatsItemDto> stats_data;
}

