package com.ato.aiproject.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpendMileageRequestDto {
    
    @NotNull(message = "user_exercise_id는 필수입니다")
    private Long user_exercise_id;  // 마일리지로 구매(해금)할 운동의 ID
}

