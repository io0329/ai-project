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
public class UpdateUserInfoResponseDto {
    
    private Long id;
    private String login_id;
    private String nickname;
    private String birth_date;
    private Integer sex;
    private Integer balance_mileage;
}

