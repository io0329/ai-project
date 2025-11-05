package com.ato.aiproject.admin.dto;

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
public class ExerciseSelectionStatsResponseDto {
    private Boolean success;
    private Integer result_code;
    private String message;
    private StatsDataDto stats_data;
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatsDataDto {
        private String period;
        private List<ExerciseSelectionStatsDto> selection_stats;
    }
}


