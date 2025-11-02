package com.ato.aiproject.admin.dto;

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
public class AdminInquiryDetailResponseDto {
    
    @JsonProperty("success")
    private Boolean success;
    
    @JsonProperty("result_code")
    private Integer resultCode;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("inquiry_detail")
    private AdminInquiryDetailDto inquiryDetail;
    
    public static AdminInquiryDetailResponseDto success(String message, AdminInquiryDetailDto inquiryDetail) {
        return AdminInquiryDetailResponseDto.builder()
                .success(true)
                .resultCode(200)
                .message(message)
                .inquiryDetail(inquiryDetail)
                .build();
    }
    
    public static AdminInquiryDetailResponseDto error(Integer code, String message) {
        return AdminInquiryDetailResponseDto.builder()
                .success(false)
                .resultCode(code)
                .message(message)
                .build();
    }
}

