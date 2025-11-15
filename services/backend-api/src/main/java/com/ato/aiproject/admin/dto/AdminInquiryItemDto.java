package com.ato.aiproject.admin.dto;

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
public class AdminInquiryItemDto {
    
    private Long inquiry_id;        // 문의 ID
    private String category;        // 문의 카테고리 (QNA, REPORT, FEEDBACK)
    private String title;           // 문의 제목
    private String user_nickname;   // 작성자 닉네임
    private String created_at;      // 문의 작성 시간
    private String status;          // 문의 상태 (PENDING, IN_PROGRESS, COMPLETED)
}

