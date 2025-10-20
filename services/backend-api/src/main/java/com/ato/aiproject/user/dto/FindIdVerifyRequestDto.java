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
public class FindIdVerifyRequestDto {
    
    @NotNull(message = "인증 코드를 입력해주세요")
    private Long code;
}

