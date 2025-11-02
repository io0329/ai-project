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
public class UserInfoApiResponseDto {
    
    @JsonProperty("success")
    private Boolean success;
    
    @JsonProperty("result_code")
    private Integer resultCode;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("user_info")
    private UserInfoResponseDto userInfo;
    
    public static UserInfoApiResponseDto success(String message, UserInfoResponseDto userInfo) {
        return UserInfoApiResponseDto.builder()
                .success(true)
                .resultCode(200)
                .message(message)
                .userInfo(userInfo)
                .build();
    }
    
    public static UserInfoApiResponseDto error(Integer code, String message) {
        return UserInfoApiResponseDto.builder()
                .success(false)
                .resultCode(code)
                .message(message)
                .build();
    }
}

