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
public class UpdateUserInfoCustomResponseDto {
    private Boolean success;
    private Integer result_code;
    private String message;
    private UpdateUserInfoResponseDto updated_user_info;
}

