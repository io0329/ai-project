package com.ato.aiproject.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyEmailRequestDto {
    
    @NotNull(message = "인증 코드는 필수입니다")
    @JsonProperty("code")
    private Long code;
}


