package com.dongyang.assetmanager.service;

import com.dongyang.assetmanager.dto.DashboardSummary;
import com.dongyang.assetmanager.entity.AssetStatus;
import com.dongyang.assetmanager.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// 대시보드 KPI 집계 서비스.
// 자산을 상태별로 세어 KPI 카드와 도넛 차트 데이터를 만듭니다.
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AssetRepository assetRepository;

    public DashboardSummary summary() {
        long total     = assetRepository.count();
        long available = assetRepository.countByStatus(AssetStatus.AVAILABLE);
        long inUse     = assetRepository.countByStatus(AssetStatus.IN_USE);
        long repair    = assetRepository.countByStatus(AssetStatus.REPAIR);
        long disposed  = assetRepository.countByStatus(AssetStatus.DISPOSED);

        return new DashboardSummary(total, available, inUse, repair, disposed);
    }
}
