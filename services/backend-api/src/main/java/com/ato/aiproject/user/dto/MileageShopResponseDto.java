package com.ato.aiproject.user.dto;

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
public class MileageShopResponseDto {
    
    private List<MileageShopItemDto> mileage_shop;  // 마일리지 상점 목록
}

