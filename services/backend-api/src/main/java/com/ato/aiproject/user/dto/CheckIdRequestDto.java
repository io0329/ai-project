    package com.ato.aiproject.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CheckIdRequestDto {
    
    @NotBlank(message = "아이디를 입력해주세요")
    private String login_id;
}

