package com.ato.aiproject.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminCreateUserRequestDto {
    
    @NotBlank(message = "로그인 아이디는 필수입니다")
    private String login_id;
    
    @NotBlank(message = "비밀번호는 필수입니다")
    private String password;
    
    @NotBlank(message = "닉네임은 필수입니다")
    private String nickname;
}

