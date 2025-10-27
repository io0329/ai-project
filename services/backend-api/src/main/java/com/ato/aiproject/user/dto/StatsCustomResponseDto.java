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
public class StatsCustomResponseDto {
    private Boolean success;
    private Integer result_code;
    private String message;
    private String type;
    private String period;
    private List<ExerciseStatsItemDto> stats_data;
}

