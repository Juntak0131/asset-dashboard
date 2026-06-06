package com.dongyang.assetmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 대시보드 상단 KPI 카드 + 도넛 차트에 필요한 집계 값을 한 번에 담아 보내는 응답 DTO.
@Getter
@AllArgsConstructor
public class DashboardSummary {
    private long total;       // 전체 자산 수
    private long available;   // 사용가능
    private long inUse;       // 사용중
    private long repair;      // 수리중
    private long disposed;    // 폐기
}
