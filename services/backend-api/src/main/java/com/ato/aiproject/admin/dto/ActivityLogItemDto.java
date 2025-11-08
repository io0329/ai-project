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
public class ActivityLogItemDto {
    
    private Long log_id;           // 로그 ID
    private String admin_id;       // 관리자 로그인 ID
    private String admin_name;     // 관리자 이름
    private String target_table;   // 수정된 테이블
    private String target_id;      // 수정된 데이터 ID
    private String target_column;  // 수정된 컬럼
    private String target_value;   // 변경된 값
    private String comment;        // 설명
    private String edited_at;      // 수정 일시
}

