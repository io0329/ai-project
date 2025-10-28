package com.ato.aiproject.user.dto;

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
public class SpendMileageResponseDto {
    
    private Integer new_balance_mileage;  // 처리 후 마일리지 잔액
    private String exercise_name;  // 구매한 운동 이름
    private Long user_exercise_id;  // 생성된 user_exercise ID
}

