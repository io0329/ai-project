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
public class InquiryRequestDto {
    
    @NotBlank(message = "카테고리는 필수입니다")
    private String category;  // 문의 분류 (QNA, REPORT, FEEDBACK)
    
    @NotBlank(message = "제목은 필수입니다")
    private String title;     // 문의 제목
    
    @NotBlank(message = "내용은 필수입니다")
    private String content;   // 문의 내용
}
