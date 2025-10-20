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
public class PasswordResetConfirmDto {
    
    @NotBlank(message = "새 비밀번호를 입력해주세요")
    private String newPassword;
    
    @NotBlank(message = "비밀번호 확인을 입력해주세요")
    private String confirmPassword;
}

