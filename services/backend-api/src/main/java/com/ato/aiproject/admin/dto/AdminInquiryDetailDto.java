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
public class AdminInquiryDetailDto {
    
    private Long inquiry_id;            // 문의 ID
    private UserInfoDto user_info;      // 작성자 정보
    private String category;            // 문의 카테고리
    private String title;               // 문의 제목
    private String content;             // 문의 내용
    private String created_at;          // 문의 작성 시간
    private String status;              // 문의 상태 (PENDING, IN_PROGRESS, COMPLETED)
    private RepliesDetailDto replies_detail;  // 답변 정보 (없으면 null)
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserInfoDto {
        private Long user_id;           // 사용자 ID
        private String nickname;        // 닉네임
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RepliesDetailDto {
        private Long reply_id;          // 답변 ID
        private AdminInfoDto admin_info; // 답변 관리자 정보 (replied_content, replied_at 포함)
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AdminInfoDto {
        private String admin_name;      // 관리자 이름
        private String replied_content;  // 답변 내용
        private String replied_at;       // 답변 작성 시간
    }
}

