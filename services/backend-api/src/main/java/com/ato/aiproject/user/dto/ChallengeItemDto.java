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
public class ChallengeItemDto {
    private String quest_title;
    private String quest_type;
    private Integer target_value;
    private Integer current_value;
    private Integer reward_mileage;
    private String status;
}

