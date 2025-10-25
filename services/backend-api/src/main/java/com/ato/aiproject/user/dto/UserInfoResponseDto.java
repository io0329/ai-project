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
public class UserInfoResponseDto {
    
    private Long id;
    private String login_id;
    private String nickname;
    private String birth_date;  // "1995-08-04"
    private String email;
    private Integer sex;  // 0=여성, 1=남성
    private Integer balance_mileage;
    private String created_at;  // "2025-09-01 12:00:00"
}

