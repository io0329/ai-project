package com.ato.aiproject.admin.dto;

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
public class AdminUserDetailDto {
    
    private Long user_id;
    private String login_id;
    private String nickname;
    private String email;
    private String birth_date;  // "1990-05-15"
    private Integer sex;  // 0=여성, 1=남성
    private Integer balance_mileage;
    private String created_at;  // "2025-10-01 10:00:00"
    private String updated_at;  // "2025-10-05 14:20:00"
}

