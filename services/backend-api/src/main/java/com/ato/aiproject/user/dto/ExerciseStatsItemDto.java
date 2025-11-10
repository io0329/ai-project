package com.ato.aiproject.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseStatsItemDto {
    private String date;  // 날짜 (yyyy-MM-dd)
    private BigDecimal avg_accuracy;  // 평균 정확도
    private Integer total_count;  // 총 운동 횟수
    private Integer total_duration_sec;  // 총 운동 시간 (초)
}

