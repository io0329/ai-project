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
public class MileageShopItemDto {
    
    private Long user_exercise_id;  // 운동 ID (Exercise의 ID)
    private String category;  // 카테고리 (서서, 앉아서, 누워서)
    private String exercise;  // 운동 이름
    private Integer amount;   // 가격 (마일리지)
}

