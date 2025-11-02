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
public class DashboardResponseDto {
    
    private Integer total_users;              // 전체 사용자 수
    private Integer new_signups_today;        // 오늘 신규 가입자 수
    private Integer pending_inquiries;        // 미처리 문의 수
    private Integer total_exercises_served;   // 제공 중인 운동 종류 수
}
