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
public class ExerciseRecordItemDto {
    
    private Long record_id;
    private String exercise_name;
    private String exercise_category;
    private String started_at;  // "2025-10-08 10:00:00"
    private Integer total_duration_sec;
    private Integer total_count;
    private BigDecimal avg_accuracy;
    private String video_path;
}

