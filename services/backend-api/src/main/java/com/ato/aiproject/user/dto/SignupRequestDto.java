package com.ato.aiproject.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignupRequestDto {
    
    @NotBlank(message = "로그인 아이디는 필수입니다")
    @Size(max = 64, message = "로그인 아이디는 64자 이하여야 합니다")
    @JsonProperty("login_id")
    private String loginId;
    
    @NotBlank(message = "비밀번호는 필수입니다")
    @JsonProperty("password")
    private String password;
    
    @NotBlank(message = "닉네임은 필수입니다")
    @Size(max = 64, message = "닉네임은 64자 이하여야 합니다")
    @JsonProperty("nickname")
    private String nickname;
    
    @NotBlank(message = "이메일은 필수입니다")
    @Email(message = "올바른 이메일 형식이 아닙니다")
    @JsonProperty("email")
    private String email;
    
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "생년월일 형식은 YYYY-MM-DD여야 합니다")
    @JsonProperty("birth_date")
    private String birthDate;
    
    @Min(value = 0, message = "성별은 0 또는 1이어야 합니다")
    @Max(value = 1, message = "성별은 0 또는 1이어야 합니다")
    @JsonProperty("sex")
    private Integer sex;
}
