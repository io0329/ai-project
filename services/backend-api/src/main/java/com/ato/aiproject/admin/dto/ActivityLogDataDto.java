package com.ato.aiproject.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityLogDataDto {
    
    private Integer total_pages;  // 전체 페이지 수
    private List<ActivityLogItemDto> logs;  // 로그 목록
}

