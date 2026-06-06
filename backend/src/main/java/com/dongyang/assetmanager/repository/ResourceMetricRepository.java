package com.dongyang.assetmanager.repository;

import com.dongyang.assetmanager.entity.ResourceMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResourceMetricRepository extends JpaRepository<ResourceMetric, Long> {
    // 측정 시각 내림차순으로 상위 N개만 조회 — 차트에 보여줄 최근 데이터
    // (findTop14...처럼 숫자를 메서드명에 넣으면 LIMIT가 자동 적용됩니다)
    List<ResourceMetric> findTop14ByOrderByMeasuredAtDesc();
}
