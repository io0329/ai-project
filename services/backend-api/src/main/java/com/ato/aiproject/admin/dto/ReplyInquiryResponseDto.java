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
public class ReplyInquiryResponseDto {
    
    private ReplyInfoDto reply_info;  // 등록된 답변 정보
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReplyInfoDto {
        private Long inquiry_id;        // 문의 ID
        private String admin_name;      // 답변 관리자 이름
        private String replied_content; // 답변 내용
    }
}

