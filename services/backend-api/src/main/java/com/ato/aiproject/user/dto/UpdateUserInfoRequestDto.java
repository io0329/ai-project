package com.ato.aiproject.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserInfoRequestDto {
    
    private String nickname;      // (Optional) 변경할 닉네임
    private String birth_date;    // (Optional) 변경할 생년월일 (예: "2000-01-01")
    private Integer sex;          // (Optional) 변경할 성별 (0=여성, 1=남성)
}

