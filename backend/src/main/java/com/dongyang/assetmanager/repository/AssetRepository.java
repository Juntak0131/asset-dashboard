package com.dongyang.assetmanager.repository;

import com.dongyang.assetmanager.entity.Asset;
import com.dongyang.assetmanager.entity.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    // 상태별 자산 개수 — 대시보드 도넛 차트에서 사용 (예: 사용중 자산 수)
    long countByStatus(AssetStatus status);

    // 자산명에 특정 키워드가 포함된 자산 검색 (대소문자 무시) — 검색 기능
    List<Asset> findByNameContainingIgnoreCase(String keyword);
}
