package com.ato.aiproject.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminUpdateUserRequestDto {
    
    private String nickname;          // (Optional) 변경할 닉네임
    private Boolean role;             // 사용자 역할/정지 여부 (true=사용, false=정지)
    private Integer balance_mileage;  // (Optional) 변경할 마일리지 잔액
}

