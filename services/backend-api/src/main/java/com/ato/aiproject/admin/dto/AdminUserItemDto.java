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
public class AdminUserItemDto {
    
    private Long user_id;
    private String login_id;
    private String nickname;
    private String created_at;  // "2025-10-01 10:00:00" 형식
}

