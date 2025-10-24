package com.ato.aiproject.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MileageLedgerItemDto {
    
    private String type;  // "적립" or "사용"
    private Integer amount;  // 금액 (적립은 양수, 사용은 음수)
    private String reason;  // 적립/사용 사유
    private LocalDateTime date;  // 날짜
}

