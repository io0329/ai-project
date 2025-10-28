package com.ato.aiproject.user.dto;

import jakarta.validation.constraints.NotNull;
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
public class RecordRequestDto {
    @NotNull(message = "user_exercise_id는 필수입니다")
    private Long user_exercise_id;
    
    @NotNull(message = "started_at은 필수입니다")
    private String started_at;  // yyyy-MM-dd HH:mm:ss
    
    @NotNull(message = "total_duration_sec는 필수입니다")
    private Integer total_duration_sec;
    
    @NotNull(message = "total_count는 필수입니다")
    private Integer total_count;
    
    @NotNull(message = "avg_accuracy는 필수입니다")
    private Float avg_accuracy;
    
    @NotNull(message = "영상기록경로는 필수입니다")
    private String save_path;
}
