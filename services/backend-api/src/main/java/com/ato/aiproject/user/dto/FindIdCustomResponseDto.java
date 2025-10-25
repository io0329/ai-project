package com.ato.aiproject.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class FindIdCustomResponseDto {
    
    private Boolean success;
    
    @JsonProperty("result_code")
    private Integer resultCode;
    
    private String message;
    
    @JsonProperty("login_id")
    private String loginId;
}

