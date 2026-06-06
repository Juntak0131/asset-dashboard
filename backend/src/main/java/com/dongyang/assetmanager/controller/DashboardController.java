package com.dongyang.assetmanager.controller;

import com.dongyang.assetmanager.dto.DashboardSummary;
import com.dongyang.assetmanager.entity.ResourceMetric;
import com.dongyang.assetmanager.service.DashboardService;
import com.dongyang.assetmanager.service.ResourceMetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 대시보드 컨트롤러: KPI 집계 + 실시간 메트릭 제공.
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final ResourceMetricService resourceMetricService;

    // KPI 카드 + 도넛 차트용 집계 값
    @GetMapping("/summary")
    public DashboardSummary summary() {
        return dashboardService.summary();
    }

    // 실시간 차트용 최근 측정값 (프론트가 3초마다 폴링)
    @GetMapping("/metrics")
    public List<ResourceMetric> metrics() {
        return resourceMetricService.recent();
    }
}
