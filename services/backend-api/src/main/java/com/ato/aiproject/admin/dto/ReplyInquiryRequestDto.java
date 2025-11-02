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
public class ReplyInquiryRequestDto {
    
    @NotBlank(message = "답변 내용은 필수입니다")
    private String replied_content;  // 관리자가 작성할 답변 내용
}

