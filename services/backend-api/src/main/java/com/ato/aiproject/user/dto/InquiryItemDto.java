package com.ato.aiproject.user.dto;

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
public class InquiryItemDto {
    
    private Long inquiry_id;        // 문의 ID
    private String category;        // 문의 카테고리 (QNA, REPORT, SUGGESTION)
    private String title;           // 문의 제목
    private String status;          // 문의 상태 (답변 완료, 처리중)
    private String created_at;      // 문의 작성 시간
}

